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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class JwtProviderTest {

  private RSAKey trustedKey;
  private JwtProvider jwtProvider;

  @BeforeEach
  public void setUp() throws JOSEException {
    trustedKey = newKey("trusted");
    String jwksJson =
        Base64.getEncoder()
            .encodeToString(
                new JWKSet(trustedKey).toString(false).getBytes(StandardCharsets.UTF_8));
    jwtProvider = new JwtProvider(jwksJson);
  }

  private static RSAKey newKey(String kid) throws JOSEException {
    return new RSAKeyGenerator(2048)
        .keyID(kid)
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(JWSAlgorithm.RS256)
        .generate();
  }

  private static String sign(RSAKey key) throws JOSEException {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
            new JWTClaimsSet.Builder().subject("user@example.com").build());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void getUserNameFromJwtTokenValidSignature() throws Exception {
    Assertions.assertEquals(
        "user@example.com", jwtProvider.getUserNameFromJwtToken(sign(trustedKey)));
  }

  @Test
  public void getUserNameFromJwtTokenRejectsForgedSignature() throws Exception {
    String forged = sign(newKey("attacker"));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(forged));
  }

  @Test
  public void getUserNameFromJwtTokenRejectsUnsignedToken() {
    String unsigned =
        new PlainJWT(new JWTClaimsSet.Builder().subject("admin@example.com").build()).serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(unsigned));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(unsigned));
  }

  @Test
  public void getUserNameFromJwtTokenRejectsNull() {
    Assertions.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(null));
  }
}
