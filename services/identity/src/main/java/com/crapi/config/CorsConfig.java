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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Single CORS policy for the identity service. Cross-origin requests are rejected (same-origin
 * only) unless explicit origins are listed in the CORS_ALLOWED_ORIGINS environment variable
 * (comma separated). A wildcard origin is never accepted.
 */
@Configuration
public class CorsConfig {

  @Value("${app.cors.allowed-origins:}")
  private String allowedOrigins;

  static List<String> parseOrigins(String value) {
    List<String> origins = new ArrayList<>();
    if (value == null) {
      return origins;
    }
    for (String origin : Arrays.asList(value.split(","))) {
      String trimmed = origin.trim();
      if (!trimmed.isEmpty() && !"*".equals(trimmed)) {
        origins.add(trimmed);
      }
    }
    return origins;
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    List<String> origins = parseOrigins(allowedOrigins);
    if (origins.isEmpty()) {
      // No configuration registered: browsers get no CORS headers (same-origin only).
      return source;
    }
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(origins);
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
    configuration.setAllowCredentials(false);
    configuration.setMaxAge(3600L);
    source.registerCorsConfiguration("/identity/**", configuration);
    return source;
  }
}
