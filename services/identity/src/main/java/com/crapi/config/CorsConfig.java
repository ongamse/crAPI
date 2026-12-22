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

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Central CORS policy. Cross origin access is limited to the origins listed in the
 * CORS_ALLOWED_ORIGINS property (comma separated, wildcards are ignored) plus the public origin the
 * bundled web gateway forwards in X-Forwarded-Host. Credentials are never allowed.
 */
@Configuration
public class CorsConfig {

  private static final String FORWARDED_HOST_HEADER = "X-Forwarded-Host";

  private final List<String> allowedOrigins;

  public CorsConfig(@Value("${app.cors.allowed-origins:}") String allowedOrigins) {
    this.allowedOrigins =
        Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .filter(origin -> !origin.isEmpty() && !origin.contains("*"))
            .collect(Collectors.toList());
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    return this::buildConfiguration;
  }

  CorsConfiguration buildConfiguration(HttpServletRequest request) {
    List<String> origins = new ArrayList<>(allowedOrigins);
    String origin = request.getHeader("Origin");
    String forwardedHost = request.getHeader(FORWARDED_HOST_HEADER);
    if (origin != null && forwardedHost != null && !forwardedHost.isEmpty()) {
      if (origin.equals("http://" + forwardedHost) || origin.equals("https://" + forwardedHost)) {
        origins.add(origin);
      }
    }
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(origins);
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
    configuration.setAllowCredentials(false);
    configuration.setMaxAge(1800L);
    return configuration;
  }
}
