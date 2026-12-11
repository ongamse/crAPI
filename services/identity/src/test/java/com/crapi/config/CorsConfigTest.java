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

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

public class CorsConfigTest {

  @Test
  public void parseOriginsEmptyMeansNoOrigins() {
    Assertions.assertTrue(CorsConfig.parseOrigins(null).isEmpty());
    Assertions.assertTrue(CorsConfig.parseOrigins("").isEmpty());
    Assertions.assertTrue(CorsConfig.parseOrigins(" , ").isEmpty());
  }

  @Test
  public void parseOriginsDropsWildcard() {
    Assertions.assertEquals(
        Collections.singletonList("https://crapi.example.com"),
        CorsConfig.parseOrigins("*, https://crapi.example.com"));
    Assertions.assertEquals(
        Arrays.asList("https://a.example.com", "https://b.example.com"),
        CorsConfig.parseOrigins("https://a.example.com, https://b.example.com"));
  }

  @Test
  public void sourceRejectsCrossOriginWhenUnconfigured() {
    CorsConfig config = new CorsConfig();
    ReflectionTestUtils.setField(config, "allowedOrigins", "");
    CorsConfigurationSource source = config.corsConfigurationSource();
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/identity/api/v2/user");
    request.setServletPath("/identity/api/v2/user");
    Assertions.assertNull(source.getCorsConfiguration(request));
  }

  @Test
  public void sourceAllowsOnlyConfiguredOrigins() {
    CorsConfig config = new CorsConfig();
    ReflectionTestUtils.setField(config, "allowedOrigins", "https://crapi.example.com");
    CorsConfigurationSource source = config.corsConfigurationSource();
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/identity/api/v2/user");
    request.setServletPath("/identity/api/v2/user");
    CorsConfiguration cors = source.getCorsConfiguration(request);
    Assertions.assertNotNull(cors);
    Assertions.assertEquals(
        "https://crapi.example.com", cors.checkOrigin("https://crapi.example.com"));
    Assertions.assertNull(cors.checkOrigin("https://evil.example.com"));
  }
}
