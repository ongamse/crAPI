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

  // Comma separated exact JKU URLs that may supply verification keys (none by default)
  @Value("${app.jwkAllowedUrls:}")
  private String allowedJkuUrls;

  private KeyPair keyPair;

  private RSAKey publicRSAKey;

  private Map<String, Object> publicJwkSet;

  public JwtProvider(@Value("${app.jwksJson:}") String jwksJson) {
    try {
      JWKSet jwkSet;
      RSAKey rsaKey;
      if (jwksJson == null || jwksJson.isBlank()) {
        // No signing key supplied: generate an ephemeral key at runtime instead of shipping one.
        // Tokens issued before a restart become invalid. Supply a key via the JWKS env var
        // (base64 encoded JWKS json) to keep a stable key.
        log.warn("No JWKS key supplied (JWKS is empty); generating an ephemeral RSA signing key");
        rsaKey =
            new RSAKeyGenerator(2048)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .keyIDFromThumbprint(true)
                .generate();
        jwkSet = new JWKSet(rsaKey);
      } else {
        Base64.Decoder decoder = Base64.getDecoder();
        InputStream jwksStream = new ByteArrayInputStream(decoder.decode(jwksJson));
        jwkSet = JWKSet.load(jwksStream);
        jwksStream.close();
        List<JWK> keys = jwkSet.getKeys();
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
    // The signature must be verified before any claim is trusted.
    SignedJWT signedJWT = SignedJWT.parse(token);
    if (!isSignatureValid(signedJWT)) {
      throw new ParseException("JWT signature verification failed", 0);
    }
    return signedJWT.getJWTClaimsSet().getSubject();
  }

  // Load RSA Public Key for JKU header if present and the URL is an allowlisted key source
  private RSAKey getKeyFromJkuHeader(JWSHeader header) {
    try {
      URI jku = header.getJWKURL();
      if (jku != null) {
        if (!isAllowedJku(jku)) {
          log.warn("Rejected JKU header: URL is not allowlisted");
          return null;
        }
        URLConnection connection = jku.toURL().openConnection();
        JWKSet jwkSet;
        try (InputStream in = connection.getInputStream()) {
          jwkSet = JWKSet.load(in);
        }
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

  private boolean isAllowedJku(URI jku) {
    if (allowedJkuUrls == null || allowedJkuUrls.isBlank()) {
      return false;
    }
    String candidate = jku.normalize().toString();
    for (String allowed : allowedJkuUrls.split(",")) {
      if (!allowed.isBlank() && allowed.trim().equals(candidate)) {
        return true;
      }
    }
    return false;
  }

  // Verify the token signature using only the RS256 algorithm and a trusted key source.
  private boolean isSignatureValid(SignedJWT signedJWT) {
    try {
      JWSHeader header = signedJWT.getHeader();
      Algorithm alg = header.getAlgorithm();
      log.debug("Algorithm: " + alg.getName());
      if (!Objects.equals(alg.getName(), "RS256")) {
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
      log.debug("JWT valid?: " + valid);
      return valid;
    } catch (JOSEException e) {
      log.error("JWT signature verification failed -> Message: {}", e.getMessage());
    }
    return false;
  }

  /**
   * @param authToken
   * @return true only when the token is signed and its signature verifies
   */
  public boolean validateJwtToken(String authToken) {
    try {
      SignedJWT signedJWT = SignedJWT.parse(authToken);
      return isSignatureValid(signedJWT);
    } catch (ParseException e) {
      // Unsigned (alg=none) or malformed tokens are never accepted.
      log.error("Could not parse signed JWT Token -> Message: {}", e.getMessage());
    }

    return false;
  }
}
