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

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Base64;
import java.util.Date;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class JwtProviderTest {

  private static final String SUBJECT = "user@example.com";

  private final RSAKey rsaKey = generateKey();
  private final JwtProvider jwtProvider = new JwtProvider(encodeJwks(rsaKey));

  private static RSAKey generateKey() {
    try {
      return new RSAKeyGenerator(2048)
          .keyUse(KeyUse.SIGNATURE)
          .algorithm(JWSAlgorithm.RS256)
          .keyID("test-key")
          .generate();
    } catch (JOSEException e) {
      throw new RuntimeException(e);
    }
  }

  private static String encodeJwks(RSAKey key) {
    String json = new JWKSet(key).toJSONObject(false).toString();
    return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
  }

  private String sign(JWSSigner signer, JWSAlgorithm alg, Date expiration) throws JOSEException {
    JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder().subject(SUBJECT);
    if (expiration != null) {
      claims.expirationTime(expiration);
    }
    SignedJWT jwt = new SignedJWT(new JWSHeader(alg), claims.build());
    jwt.sign(signer);
    return jwt.serialize();
  }

  @Test
  public void validTokenIsAccepted() throws Exception {
    String token =
        sign(
            new RSASSASigner(rsaKey),
            JWSAlgorithm.RS256,
            new Date(System.currentTimeMillis() + 60_000));
    Assertions.assertTrue(jwtProvider.validateJwtToken(token));
    Assertions.assertEquals(SUBJECT, jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void expiredTokenIsRejected() throws Exception {
    String token =
        sign(
            new RSASSASigner(rsaKey),
            JWSAlgorithm.RS256,
            new Date(System.currentTimeMillis() - 60_000));
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
  }

  @Test
  public void tokenSignedWithForeignKeyIsRejected() throws Exception {
    RSAKey other = generateKey();
    String token = sign(new RSASSASigner(other), JWSAlgorithm.RS256, null);
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hmacTokenSignedWithPublicKeyIsRejected() throws Exception {
    byte[] secret = rsaKey.toPublicKey().getEncoded();
    byte[] padded = new byte[Math.max(secret.length, 32)];
    System.arraycopy(secret, 0, padded, 0, secret.length);
    String token = sign(new MACSigner(padded), JWSAlgorithm.HS256, null);
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() throws Exception {
    String token =
        new PlainJWT(new JWTClaimsSet.Builder().subject(SUBJECT).build()).serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }
}
