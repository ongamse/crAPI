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
import com.nimbusds.jose.jwk.RSAKey;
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

  @Value("${app.jwkAllowedUrls:}")
  private String jwkAllowedUrls;

  private KeyPair keyPair;

  private RSAKey publicRSAKey;

  private Map<String, Object> publicJwkSet;

  public JwtProvider(@Value("${app.jwksJson}") String jwksJson) {
    try {
      Base64.Decoder decoder = Base64.getDecoder();
      InputStream jwksStream = new ByteArrayInputStream(decoder.decode(jwksJson));
      JWKSet jwkSet = JWKSet.load(jwksStream);
      jwksStream.close();
      List<JWK> keys = jwkSet.getKeys();
      if (keys.size() != 1 || !Objects.equals(keys.get(0).getAlgorithm().getName(), "RS256")) {
        throw new RuntimeException("Invalid JWKS key passed!!!");
      }

      RSAKey rsaKey = keys.get(0).toRSAKey();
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
    // Only trust the subject once the token signature has been verified
    SignedJWT signedJWT = SignedJWT.parse(token);
    if (!verifySignature(signedJWT)) {
      throw new ParseException("Invalid JWT signature", 0);
    }
    return signedJWT.getJWTClaimsSet().getSubject();
  }

  // Load RSA Public Key for JKU header if present and the JKU URL is explicitly allowlisted
  private RSAKey getKeyFromJkuHeader(JWSHeader header) {
    try {
      URI jku = header.getJWKURL();
      if (jku != null && isAllowedJku(jku)) {
        URLConnection connection = jku.toURL().openConnection();
        JWKSet jwkSet;
        try (InputStream jwksStream = connection.getInputStream()) {
          jwkSet = JWKSet.load(jwksStream);
        }
        log.info("JWKSet from URL : " + jwkSet.toString(false));
        JWK key = jwkSet.getKeyByKeyId(header.getKeyID());
        if (key != null
            && key.getAlgorithm() != null
            && Objects.equals(key.getAlgorithm().getName(), "RS256")) {
          return key.toRSAKey().toPublicJWK();
        }
      }
    } catch (IOException | ParseException e) {
      return null;
    }

    return null;
  }

  // JKU URLs are attacker controlled; only fetch keys from URLs configured by the operator
  private boolean isAllowedJku(URI jku) {
    if (jwkAllowedUrls == null || jwkAllowedUrls.isBlank()) {
      return false;
    }
    for (String allowed : jwkAllowedUrls.split(",")) {
      if (!allowed.isBlank() && jku.toString().equals(allowed.trim())) {
        return true;
      }
    }
    return false;
  }

  // Verify the signature with the server RSA key (or an allowlisted JKU key). RSA PKCS#1 only;
  // HS*, PS*, ES* and "none" are rejected.
  private boolean verifySignature(SignedJWT signedJWT) {
    try {
      JWSHeader header = signedJWT.getHeader();
      JWSAlgorithm alg = header.getAlgorithm();
      if (!JWSAlgorithm.RS256.equals(alg)
          && !JWSAlgorithm.RS384.equals(alg)
          && !JWSAlgorithm.RS512.equals(alg)) {
        log.debug("Unsupported JWT algorithm: " + header.getAlgorithm());
        return false;
      }
      RSAKey verificationKey = getKeyFromJkuHeader(header);
      JWSVerifier verifier;
      if (verificationKey == null) {
        verifier = new RSASSAVerifier(this.publicRSAKey);
      } else {
        verifier = new RSASSAVerifier(verificationKey);
      }
      boolean valid = signedJWT.verify(verifier);
      if (valid) {
        // API keys carry no expiry; session tokens must not be expired
        Date exp = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (exp != null && exp.before(new Date())) {
          valid = false;
        }
      }
      log.debug("JWT valid?: " + valid);
      return valid;
    } catch (ParseException e) {
      log.error("Could not read JWT claims -> Message: %d", e);
    } catch (JOSEException e) {
      log.error("JWT signature verification failed -> Message: %d", e);
    }
    return false;
  }

  /**
   * @param authToken
   * @return true only when the token is a signed JWT with a valid signature
   */
  public boolean validateJwtToken(String authToken) {
    try {
      return verifySignature(SignedJWT.parse(authToken));
    } catch (ParseException e) {
      log.error("Could not parse JWT Token -> Message: %d", e);
    }

    return false;
  }
}
