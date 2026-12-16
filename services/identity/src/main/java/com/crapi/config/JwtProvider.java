/*
 * Licensed under the Apache License, Version 2.0 (the “License”);
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an “AS IS” BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.crapi.config;

import com.crapi.entity.User;
import com.crapi.repository.UserRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.SignedJWT;
import io.jsonwebtoken.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLConnection;
import java.security.KeyPair;
import java.text.ParseException;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtProvider {

  @Autowired private UserRepository userRepository;

  @Value("${app.jwtExpiration}")
  private String jwtExpiration;

  private KeyPair keyPair;

  private RSAKey publicRSAKey;

  private Map<String, Object> publicJwkSet;

  public JwtProvider(@Value("${app.jwksJson}") String jwksJson) {
    try {
      JWKSet jwkSet = new JWKSet();
      if (jwksJson != null && !jwksJson.isBlank()) {
        Base64.Decoder decoder = Base64.getDecoder();
        InputStream jwksStream = new ByteArrayInputStream(decoder.decode(jwksJson));
        jwkSet = JWKSet.load(jwksStream);
        jwksStream.close();
      }
      List<JWK> keys = jwkSet.getKeys();
      RSAKey rsaKey;
      if (keys.isEmpty()) {
        // No signing key supplied at runtime (JWKS env / mounted jwks.json): generate an
        // ephemeral key so that no private key material has to be stored in the repository.
        log.warn("No JWKS signing key supplied; generating an ephemeral RSA key");
        rsaKey =
            new RSAKeyGenerator(2048)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .keyIDFromThumbprint(true)
                .generate();
        jwkSet = new JWKSet(rsaKey);
      } else {
        if (keys.size() != 1 || !Objects.equals(keys.get(0).getAlgorithm().getName(), "RS256")) {
          throw new RuntimeException("Invalid JWKS key passed!!!");
        }
        rsaKey = keys.get(0).toRSAKey();
      }

      this.publicRSAKey = rsaKey.toPublicJWK();
      this.keyPair = rsaKey.toKeyPair();
      this.publicJwkSet = jwkSet.toJSONObject();
    } catch (IOException | ParseException | JOSEException e) {
      throw new RuntimeException(e);
    }
  }

  public String getPublicJwkSet() {
    Gson gson = new GsonBuilder().setPrettyPrinting().create();
    return gson.toJson(this.publicJwkSet);
  }

  /**
   * @param user
   * @return generated token with expire date
   */
  public String generateJwtToken(User user) {
    int jwtExpirationInt;
    if (jwtExpiration.contains("e+")) jwtExpirationInt = new BigDecimal(jwtExpiration).intValue();
    else jwtExpirationInt = Integer.parseInt(jwtExpiration);
    JwtBuilder builder =
        Jwts.builder()
            .subject(user.getEmail())
            .issuedAt(new Date())
            .expiration(new Date((new Date()).getTime() + jwtExpirationInt))
            .claim("role", user.getRole().getName())
            .signWith(this.keyPair.getPrivate());
    String jwt = builder.compact();
    return jwt;
  }

  /**
   * @param user
   * @return generated apikey token without expiry date
   */
  public String generateApiKey(User user) {
    JwtBuilder builder =
        Jwts.builder()
            .subject(user.getEmail())
            .issuedAt(new Date())
            .claim("role", user.getRole().getName())
            .signWith(this.keyPair.getPrivate());
    String jwt = builder.compact();
    return jwt;
  }

  /**
   * @param token
   * @return username from JWT Token
   */
  public String getUserNameFromJwtToken(String token) throws ParseException {
    // Claims are only trusted after the signature has been verified (fail closed)
    SignedJWT signedJWT = SignedJWT.parse(token);
    try {
      if (!verifySignature(signedJWT)) {
        throw new ParseException("JWT signature verification failed", 0);
      }
    } catch (JOSEException e) {
      throw new ParseException("JWT signature verification failed: " + e.getMessage(), 0);
    }
    return signedJWT.getJWTClaimsSet().getSubject();
  }

  /**
   * Verifies the signature of a parsed JWT with the trusted key (JWKS or key resolved from JKU
   * header).
   *
   * @param signedJWT parsed token
   * @return true only when the signature is cryptographically valid
   */
  private boolean verifySignature(SignedJWT signedJWT) throws JOSEException {
    JWSHeader header = signedJWT.getHeader();
    Algorithm alg = header.getAlgorithm();
    // JWT Algorithm confusion vulnerability
    log.debug("Algorithm: " + alg.getName());
    if (Objects.equals(alg.getName(), "HS256")) {
      // HMAC tokens are never accepted: tokens are issued with RS256 only
      return false;
    }
    JWSVerifier verifier;
    RSAKey verificationKey = getKeyFromJkuHeader(header);
    if (verificationKey == null) {
      log.debug("Key from JWKS: " + this.publicRSAKey.toJSONString());
      verifier = new RSASSAVerifier(this.publicRSAKey);
    } else {
      log.debug("Key from JKU: " + verificationKey.toJSONString());
      verifier = new RSASSAVerifier(verificationKey);
    }
    boolean valid = signedJWT.verify(verifier);
    log.debug("JWT valid?: " + valid);
    return valid;
  }

  // Load RSA Public Key for JKU header if present
  private RSAKey getKeyFromJkuHeader(JWSHeader header) {
    try {
      URI jku = header.getJWKURL();
      if (jku != null) {
        URLConnection connection = jku.toURL().openConnection();
        JWKSet jwkSet = JWKSet.load(connection.getInputStream());
        connection.getInputStream().close();
        log.info("JWKSet from URL : " + jwkSet.toString(false));
        JWK key = jwkSet.getKeyByKeyId(header.getKeyID());
        if (key != null && Objects.equals(key.getAlgorithm().getName(), "RS256")) {
          return key.toRSAKey().toPublicJWK();
        }
      }
    } catch (IOException | ParseException e) {
      return null;
    }

    return null;
  }

  /**
   * @param authToken
   * @return validate token expire and true boolean
   */
  public boolean validateJwtToken(String authToken) {
    try {
      SignedJWT signedJWT = SignedJWT.parse(authToken);
      return verifySignature(signedJWT);
    } catch (ParseException e) {
      // Unsigned (alg=none) or malformed tokens are never valid
      log.error("Could not parse signed JWT Token -> Message: %d", e);
    } catch (JOSEException e) {
      log.error("RSA JWK Extraction failed -> Message: %d", e);
    }

    return false;
  }
}
