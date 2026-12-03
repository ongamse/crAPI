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
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Base64;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

public class JwtProviderTest {

  private static RSAKey signingKey;
  private static RSAKey otherKey;
  private static JwtProvider jwtProvider;

  @BeforeClass
  public static void setUp() throws Exception {
    signingKey = newKey("test-key");
    otherKey = newKey("other-key");
    String jwksText = new JWKSet(signingKey).toJSONObject(false).toString();
    String jwksJson =
        Base64.getEncoder().encodeToString(jwksText.getBytes(StandardCharsets.UTF_8));
    jwtProvider = new JwtProvider(jwksJson);
  }

  private static RSAKey newKey(String kid) throws Exception {
    return new RSAKeyGenerator(2048)
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(JWSAlgorithm.RS256)
        .keyID(kid)
        .generate();
  }

  private static JWTClaimsSet claims() {
    return new JWTClaimsSet.Builder().subject("victim@example.com").build();
  }

  private static String sign(RSAKey key, JWSHeader header) throws Exception {
    SignedJWT jwt = new SignedJWT(header, claims());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void missingJwksGeneratesEphemeralKey() throws Exception {
    JwtProvider ephemeral = new JwtProvider("");
    Assert.assertTrue(ephemeral.getPublicJwkSet().contains("\"RSA\""));
    Assert.assertFalse(ephemeral.getPublicJwkSet().contains("\"d\""));
    String token = sign(signingKey, new JWSHeader.Builder(JWSAlgorithm.RS256).build());
    Assert.assertFalse(ephemeral.validateJwtToken(token));
  }

  @Test
  public void validTokenIsAccepted() throws Exception {
    String token =
        sign(signingKey, new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build());
    Assert.assertTrue(jwtProvider.validateJwtToken(token));
    Assert.assertEquals("victim@example.com", jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void tokenSignedWithForeignKeyIsRejected() throws Exception {
    String token =
        sign(otherKey, new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build());
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() throws Exception {
    String token = new PlainJWT(claims()).serialize();
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hmacTokenUsingPublicKeyAsSecretIsRejected() throws Exception {
    byte[] secret =
        Base64.getEncoder()
            .encodeToString(signingKey.toPublicKey().getEncoded())
            .getBytes(StandardCharsets.UTF_8);
    SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims());
    jwt.sign(new MACSigner(secret));
    String token = jwt.serialize();
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void jkuHeaderIsNotUsedForKeyLookup() throws Exception {
    JWSHeader header =
        new JWSHeader.Builder(JWSAlgorithm.RS256)
            .keyID("other-key")
            .jwkURL(new java.net.URI("http://127.0.0.1:1/jwks.json"))
            .build();
    String token = sign(otherKey, header);
    Assert.assertFalse(jwtProvider.validateJwtToken(token));
  }

  @Test
  public void malformedTokenIsRejected() {
    Assert.assertFalse(jwtProvider.validateJwtToken("not-a-jwt"));
    Assert.assertThrows(ParseException.class, () -> jwtProvider.getUserNameFromJwtToken("x.y.z"));
  }
}
