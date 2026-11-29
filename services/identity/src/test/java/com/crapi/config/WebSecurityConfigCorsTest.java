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
import org.springframework.web.cors.CorsConfigurationSource;

public class WebSecurityConfigCorsTest {

  private CorsConfiguration configFor(String allowedOrigins) {
    WebSecurityConfig config = new WebSecurityConfig();
    ReflectionTestUtils.setField(config, "allowedOrigins", allowedOrigins);
    CorsConfigurationSource source = config.corsConfigurationSource();
    return source.getCorsConfiguration(new MockHttpServletRequest("GET", "/identity/health_check"));
  }

  @Test
  public void emptyAllowlistGrantsNoCrossOriginAccess() {
    CorsConfiguration cors = configFor("");
    Assertions.assertTrue(cors.getAllowedOrigins().isEmpty());
    Assertions.assertNull(cors.checkOrigin("https://evil.example"));
  }

  @Test
  public void onlyConfiguredOriginsAreAllowed() {
    CorsConfiguration cors = configFor(" https://crapi.example.com , http://localhost:8888 ");
    Assertions.assertEquals(
        "https://crapi.example.com", cors.checkOrigin("https://crapi.example.com"));
    Assertions.assertEquals("http://localhost:8888", cors.checkOrigin("http://localhost:8888"));
    Assertions.assertNull(cors.checkOrigin("https://evil.example"));
    Assertions.assertNotEquals(Boolean.TRUE, cors.getAllowCredentials());
  }

  @Test
  public void wildcardEntriesAreIgnored() {
    CorsConfiguration cors = configFor("*,https://*.example.com");
    Assertions.assertTrue(cors.getAllowedOrigins().isEmpty());
    Assertions.assertNull(cors.checkOrigin("https://evil.example"));
  }
}
