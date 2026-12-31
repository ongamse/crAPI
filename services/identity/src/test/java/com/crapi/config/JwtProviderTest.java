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
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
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
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class JwtProviderTest {

  private RSAKey serverKey;
  private JwtProvider jwtProvider;

  private static String jwksFor(RSAKey key) {
    String json = new JWKSet(key).toString(false);
    return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
  }

  private static RSAKey newKey(String kid) throws Exception {
    return new RSAKeyGenerator(2048)
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(JWSAlgorithm.RS256)
        .keyID(kid)
        .generate();
  }

  @Before
  public void setUp() throws Exception {
    serverKey = newKey("server");
    jwtProvider = new JwtProvider(jwksFor(serverKey) /* public+private so the key pair loads */);
  }

  private static JWTClaimsSet claims(String subject) {
    return new JWTClaimsSet.Builder().subject(subject).build();
  }

  private static String sign(RSAKey key, String subject) throws Exception {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
            claims(subject));
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  @Test
  public void validTokenIsAccepted() throws Exception {
    String token = sign(serverKey, "user@example.com");
    Assertions.assertTrue(jwtProvider.validateJwtToken(token));
    Assertions.assertEquals("user@example.com", jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void tokenSignedByOtherKeyIsRejected() throws Exception {
    String token = sign(newKey("attacker"), "admin@example.com");
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void unsignedTokenIsRejected() throws Exception {
    String token = new PlainJWT(claims("admin@example.com")).serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void hs256TokenSignedWithPublicKeyIsRejected() throws Exception {
    byte[] secret = serverKey.toPublicKey().getEncoded();
    byte[] padded = Base64.getEncoder().encode(secret);
    JWSObject jws =
        new JWSObject(
            new JWSHeader(JWSAlgorithm.HS256),
            new Payload(claims("admin@example.com").toJSONObject()));
    jws.sign(new MACSigner(padded));
    String token = jws.serialize();
    Assertions.assertFalse(jwtProvider.validateJwtToken(token));
    Assertions.assertThrows(
        ParseException.class, () -> jwtProvider.getUserNameFromJwtToken(token));
  }

  @Test
  public void jkuHeaderIsIgnored() throws Exception {
    RSAKey attacker = newKey("server");
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID("server")
                .jwkURL(new java.net.URI("http://127.0.0.1:1/jwks.json"))
                .build(),
            claims("admin@example.com"));
    jwt.sign(new RSASSASigner(attacker));
    Assertions.assertFalse(jwtProvider.validateJwtToken(jwt.serialize()));
  }

  @Test
  public void garbageTokenIsRejected() {
    Assertions.assertFalse(jwtProvider.validateJwtToken("not-a-jwt"));
  }
}
