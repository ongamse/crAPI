package com.crapi.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

class WebSecurityConfigCorsTest {

  private CorsConfiguration resolve(String allowedOrigins) {
    CorsConfigurationSource source =
        new WebSecurityConfig().corsConfigurationSource(allowedOrigins);
    return source.getCorsConfiguration(new MockHttpServletRequest("GET", "/identity/api/v2/x"));
  }

  @Test
  void unsetOriginsAllowNoCrossOrigin() {
    CorsConfiguration configuration = resolve("");
    assertNull(configuration.checkOrigin("https://evil.example"));
  }

  @Test
  void wildcardIsIgnored() {
    CorsConfiguration configuration = resolve("*");
    assertNull(configuration.checkOrigin("https://evil.example"));
  }

  @Test
  void onlyConfiguredOriginsAreAllowed() {
    CorsConfiguration configuration = resolve("https://app.example.com, https://b.example.com");
    assertEquals("https://app.example.com", configuration.checkOrigin("https://app.example.com"));
    assertEquals("https://b.example.com", configuration.checkOrigin("https://b.example.com"));
    assertNull(configuration.checkOrigin("https://evil.example"));
  }
}
