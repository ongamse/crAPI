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
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class JwtProviderTest {

  private RSAKey serverKey;
  private JwtProvider jwtProvider;

  @Before
  public void setUp() throws Exception {
    serverKey = new RSAKeyGenerator(2048).keyID("server").algorithm(JWSAlgorithm.RS256).generate();
    String jwks =
        Base64.getEncoder()
            .encodeToString(
                new JWKSet(serverKey).toString(false).getBytes(StandardCharsets.UTF_8));
    jwtProvider = new JwtProvider(jwks);
  }

  private static JWTClaimsSet claims() {
    return new JWTClaimsSet.Builder().subject("victim@example.com").build();
  }

  private String sign(RSAKey key) throws Exception {
    SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void validTokenIsAccepted() throws Exception {
    String token = sign(serverKey);
    Assert.assertTrue(jwtProvider.validateJwtToken(token));
    Assert.assertEquals("victim@example.com", jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void tokenSignedWithOtherKeyIsRejected() throws Exception {
    RSAKey attackerKey = new RSAKeyGenerator(2048).generate();
    String token = sign(attackerKey);
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() {
    String token = new PlainJWT(claims()).serialize();
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hmacTokenUsingPublicKeyAsSecretIsRejected() throws Exception {
    byte[] secret =
        Base64.getEncoder()
            .encodeToString(serverKey.toPublicKey().getEncoded())
            .getBytes(StandardCharsets.UTF_8);
    SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims());
    jwt.sign(new MACSigner(secret));
    String token = jwt.serialize();
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void nullAndMalformedTokensAreRejected() {
    Assert.assertFalse(jwtProvider.validateJwtToken(null));
    Assert.assertFalse(jwtProvider.validateJwtToken("not-a-jwt"));
  }
}
