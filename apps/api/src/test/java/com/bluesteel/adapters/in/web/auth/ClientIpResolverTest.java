package com.bluesteel.adapters.in.web.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ClientIpResolver")
class ClientIpResolverTest {

  @Test
  @DisplayName("should ignore X-Forwarded-For when trusted proxy hops is zero")
  void zeroHopsUsesRemoteAddress() {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRemoteAddr()).thenReturn("10.0.0.8");
    when(request.getHeader("X-Forwarded-For")).thenReturn("198.51.100.42");

    assertThat(new ClientIpResolver(0).resolve(request)).isEqualTo("10.0.0.8");
  }

  @Test
  @DisplayName("should take the Nth X-Forwarded-For entry from the right")
  void trustedHopsUsesRightmostPosition() {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRemoteAddr()).thenReturn("10.0.0.8");
    when(request.getHeader("X-Forwarded-For")).thenReturn("198.51.100.42, 10.0.0.7");

    assertThat(new ClientIpResolver(1).resolve(request)).isEqualTo("10.0.0.7");
  }

  @Test
  @DisplayName("should fall back to the remote address for garbage forwarded IP")
  void garbageForwardedIpFallsBack() {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRemoteAddr()).thenReturn("10.0.0.8");
    when(request.getHeader("X-Forwarded-For")).thenReturn("198.51.100.42, definitely-not-an-ip");

    assertThat(new ClientIpResolver(1).resolve(request)).isEqualTo("10.0.0.8");
  }

  @Test
  @DisplayName("should accept a valid IPv6 forwarded address")
  void validIpv6AddressIsUsed() {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRemoteAddr()).thenReturn("10.0.0.8");
    when(request.getHeader("X-Forwarded-For")).thenReturn("::1");

    assertThat(new ClientIpResolver(1).resolve(request)).isEqualTo("::1");
  }
}
