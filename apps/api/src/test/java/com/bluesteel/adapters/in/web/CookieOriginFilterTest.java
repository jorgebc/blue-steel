package com.bluesteel.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@DisplayName("CookieOriginFilter")
class CookieOriginFilterTest {

  private final CorsConfigurationSource cors =
      request -> {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("https://app.example.com"));
        return configuration;
      };

  @Test
  @DisplayName("should allow refresh when Origin is absent")
  void absentOriginAllows() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/refresh");
    MockHttpServletResponse response = new MockHttpServletResponse();

    new CookieOriginFilter(true, cors).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
  }

  @Test
  @DisplayName("should allow refresh from an allowlisted Origin")
  void allowlistedOriginAllows() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/refresh");
    request.addHeader("Origin", "https://app.example.com");
    MockHttpServletResponse response = new MockHttpServletResponse();

    new CookieOriginFilter(true, cors).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
  }

  @Test
  @DisplayName("should deny refresh from Origin null")
  void nullOriginDenied() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/refresh");
    request.addHeader("Origin", "null");
    MockHttpServletResponse response = new MockHttpServletResponse();

    new CookieOriginFilter(true, cors).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
  }

  @Test
  @DisplayName("should deny refresh from an unallowlisted Origin")
  void unallowlistedOriginDenied() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/refresh");
    request.addHeader("Origin", "https://evil.example");
    MockHttpServletResponse response = new MockHttpServletResponse();

    new CookieOriginFilter(true, cors).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
  }

  @Test
  @DisplayName("should allow emergency override to disable Origin checking")
  void disabledAllowsOrigin() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/logout");
    request.addHeader("Origin", "https://evil.example");
    MockHttpServletResponse response = new MockHttpServletResponse();

    new CookieOriginFilter(false, cors).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
  }
}
