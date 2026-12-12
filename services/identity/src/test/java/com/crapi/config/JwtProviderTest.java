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
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class JwtProviderTest {

  @Test
  public void generatesEphemeralKeyWhenNoJwksSupplied() {
    JwtProvider provider = new JwtProvider("");
    String publicJwks = provider.getPublicJwkSet();
    Assertions.assertTrue(publicJwks.contains("\"RSA\""));
  }

  @Test
  public void loadsSuppliedJwks() throws Exception {
    RSAKey key =
        new RSAKeyGenerator(2048)
            .keyUse(KeyUse.SIGNATURE)
            .algorithm(JWSAlgorithm.RS256)
            .keyID("test-key")
            .generate();
    String jwks = "{\"keys\":[" + key.toJSONString() + "]}";
    String encoded = Base64.getEncoder().encodeToString(jwks.getBytes(StandardCharsets.UTF_8));
    JwtProvider provider = new JwtProvider(encoded);
    Assertions.assertTrue(provider.getPublicJwkSet().contains("test-key"));
  }
}
