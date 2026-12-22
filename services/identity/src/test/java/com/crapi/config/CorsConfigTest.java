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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

public class CorsConfigTest {

  @Test
  public void defaultAllowsNoCrossOrigin() {
    CorsConfig config = new CorsConfig("");
    CorsConfiguration result = config.buildConfiguration(new MockHttpServletRequest());
    Assertions.assertTrue(result.getAllowedOrigins().isEmpty());
    Assertions.assertNotEquals(Boolean.TRUE, result.getAllowCredentials());
  }

  @Test
  public void wildcardOriginsAreIgnored() {
    CorsConfig config = new CorsConfig("*, https://app.example.com");
    CorsConfiguration result = config.buildConfiguration(new MockHttpServletRequest());
    Assertions.assertEquals(1, result.getAllowedOrigins().size());
    Assertions.assertEquals("https://app.example.com", result.getAllowedOrigins().get(0));
  }

  @Test
  public void forwardedHostOriginIsAllowed() {
    CorsConfig config = new CorsConfig("");
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Origin", "https://crapi.example.com:8443");
    request.addHeader("X-Forwarded-Host", "crapi.example.com:8443");
    CorsConfiguration result = config.buildConfiguration(request);
    Assertions.assertTrue(result.getAllowedOrigins().contains("https://crapi.example.com:8443"));
  }

  @Test
  public void foreignOriginIsNotAllowed() {
    CorsConfig config = new CorsConfig("");
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Origin", "https://evil.example.org");
    request.addHeader("X-Forwarded-Host", "crapi.example.com");
    CorsConfiguration result = config.buildConfiguration(request);
    Assertions.assertTrue(result.getAllowedOrigins().isEmpty());
  }
}
