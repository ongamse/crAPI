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

import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;

public class CorsConfigTest {

  private CorsConfiguration resolve(String allowedOrigins) {
    CorsConfig corsConfig = new CorsConfig();
    ReflectionTestUtils.setField(corsConfig, "allowedOrigins", allowedOrigins);
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/identity/api/auth/login");
    return corsConfig.corsConfigurationSource().getCorsConfiguration(request);
  }

  @Test
  public void allowsOnlyConfiguredOrigins() {
    CorsConfiguration configuration = resolve("https://app.example.com, http://localhost:8888");
    Assertions.assertEquals(
        "https://app.example.com", configuration.checkOrigin("https://app.example.com"));
    Assertions.assertEquals(
        "http://localhost:8888", configuration.checkOrigin("http://localhost:8888"));
    Assertions.assertNull(configuration.checkOrigin("https://evil.example.org"));
  }

  @Test
  public void wildcardOriginIsIgnoredAndCredentialsDisabled() {
    CorsConfiguration configuration = resolve("*,https://app.example.com");
    Assertions.assertNull(configuration.checkOrigin("https://evil.example.org"));
    Assertions.assertNotEquals(Boolean.TRUE, configuration.getAllowCredentials());
  }
}
