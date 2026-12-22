package com.bluesteel.adapters.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

/** Origin guard for cookie-based refresh and logout endpoints. */
@Component
public class CookieOriginFilter extends OncePerRequestFilter {

  private final boolean enabled;
  private final CorsConfigurationSource corsConfigurationSource;

  public CookieOriginFilter(
      @Value("${auth.cookie-origin-check.enabled:true}") boolean enabled,
      CorsConfigurationSource corsConfigurationSource) {
    this.enabled = enabled;
    this.corsConfigurationSource = corsConfigurationSource;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (!enabled || !isCookieEndpoint(request.getRequestURI())) {
      filterChain.doFilter(request, response);
      return;
    }

    String origin = request.getHeader("Origin");
    if (origin == null) {
      filterChain.doFilter(request, response);
      return;
    }
    if ("null".equalsIgnoreCase(origin) || !allowed(origin, request)) {
      response.setStatus(HttpServletResponse.SC_FORBIDDEN);
      response.setContentType("application/json");
      response
          .getWriter()
          .write(
              """
              {"errors":[{"code":"ORIGIN_NOT_ALLOWED","message":"Origin is not allowed","field":null}]}
              """);
      return;
    }
    filterChain.doFilter(request, response);
  }

  private boolean isCookieEndpoint(String uri) {
    return "/api/v1/auth/refresh".equals(uri) || "/api/v1/auth/logout".equals(uri);
  }

  private boolean allowed(String origin, HttpServletRequest request) {
    CorsConfiguration cors = corsConfigurationSource.getCorsConfiguration(request);
    if (cors == null) {
      return false;
    }
    List<String> allowedOrigins = cors.getAllowedOrigins();
    return allowedOrigins != null && allowedOrigins.contains(origin);
  }
}
