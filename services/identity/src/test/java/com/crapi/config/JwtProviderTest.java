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
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Base64;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class JwtProviderTest {

  private RSAKey rsaKey;
  private JwtProvider jwtProvider;

  @Before
  public void setUp() throws JOSEException {
    rsaKey = new RSAKeyGenerator(2048).algorithm(JWSAlgorithm.RS256).keyID("test-key").generate();
    String jwks = new JWKSet(rsaKey).toString(false);
    jwtProvider =
        new JwtProvider(Base64.getEncoder().encodeToString(jwks.getBytes(StandardCharsets.UTF_8)));
  }

  private String sign(RSAKey key) throws JOSEException {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build(),
            new JWTClaimsSet.Builder().subject("user@example.com").build());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void validTokenIsAccepted() throws JOSEException, ParseException {
    String token = sign(rsaKey);
    Assertions.assertTrue(jwtProvider.validateJwtToken(token));
    Assertions.assertEquals("user@example.com", jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void tokenSignedWithOtherKeyIsRejected() throws JOSEException {
    RSAKey other = new RSAKeyGenerator(2048).algorithm(JWSAlgorithm.RS256).generate();
    String token = sign(other);
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() {
    String token =
        new PlainJWT(new JWTClaimsSet.Builder().subject("admin@example.com").build()).serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hmacTokenSignedWithPublicKeyIsRejected() throws JOSEException {
    byte[] secret = new byte[32];
    java.util.Arrays.fill(secret, (byte) 1);
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader(JWSAlgorithm.HS256),
            new JWTClaimsSet.Builder().subject("admin@example.com").build());
    jwt.sign(new MACSigner(secret));
    String token = jwt.serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }
}
