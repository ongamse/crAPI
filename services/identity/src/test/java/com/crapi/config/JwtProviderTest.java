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
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class JwtProviderTest {

  private static final String SUBJECT = "user@example.com";

  private RSAKey newKey() throws Exception {
    return new RSAKeyGenerator(2048).algorithm(JWSAlgorithm.RS256).keyID("test-key").generate();
  }

  private JwtProvider newProvider(RSAKey key) {
    // JwtProvider reads the private JWK, so serialize with private parameters included.
    String json = new JWKSet(key).toString(false);
    return new JwtProvider(
        Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
  }

  private String sign(RSAKey key, JWSAlgorithm alg) throws Exception {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(alg).keyID("test-key").build(),
            new JWTClaimsSet.Builder().subject(SUBJECT).build());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void validRs256TokenIsAccepted() throws Exception {
    RSAKey key = newKey();
    JwtProvider provider = newProvider(key);
    String token = sign(key, JWSAlgorithm.RS256);
    Assertions.assertTrue(provider.validateJwtToken(token));
    Assertions.assertEquals(SUBJECT, provider.getUserNameFromJwtToken(token));
  }

  @Test
  public void tokenSignedWithOtherKeyIsRejected() throws Exception {
    JwtProvider provider = newProvider(newKey());
    String token = sign(newKey(), JWSAlgorithm.RS256);
    Assertions.assertFalse(provider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> provider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() throws Exception {
    JwtProvider provider = newProvider(newKey());
    String token = new PlainJWT(new JWTClaimsSet.Builder().subject(SUBJECT).build()).serialize();
    Assertions.assertFalse(provider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> provider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hs256TokenIsRejected() throws Exception {
    RSAKey key = newKey();
    JwtProvider provider = newProvider(key);
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader(JWSAlgorithm.HS256), new JWTClaimsSet.Builder().subject(SUBJECT).build());
    // Algorithm confusion attempt: HMAC keyed with the (public) RSA key bytes
    jwt.sign(new MACSigner(java.util.Arrays.copyOf(key.toPublicKey().getEncoded(), 64)));
    String token = jwt.serialize();
    Assertions.assertFalse(provider.validateJwtToken(token));
    Assertions.assertThrows(ParseException.class, () -> provider.getUserNameFromJwtToken(token));
  }
}
