package com.bluesteel.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@DisplayName("RequestBodyLimitFilter")
class RequestBodyLimitFilterTest {

  @Test
  @DisplayName("should reject a known-length body over the limit")
  void knownLengthOverLimitReturns413() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setContent(new byte[11]);
    MockHttpServletResponse response = new MockHttpServletResponse();

    new RequestBodyLimitFilter(10).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
  }

  @Test
  @DisplayName("should reject an unknown-length body while it is being read")
  void unknownLengthOverLimitReturns413() throws Exception {
    MockHttpServletRequest request =
        new MockHttpServletRequest() {
          @Override
          public int getContentLength() {
            return -1;
          }

          @Override
          public long getContentLengthLong() {
            return -1;
          }
        };
    request.setContent(new byte[11]);
    MockHttpServletResponse response = new MockHttpServletResponse();

    FilterChain readingChain =
        (ServletRequest req, ServletResponse res) -> {
          byte[] bytes = ((HttpServletRequest) req).getInputStream().readNBytes(11);
          assertThat(bytes).hasSize(11);
        };

    new RequestBodyLimitFilter(10).doFilter(request, response, readingChain);

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
  }

  @Test
  @DisplayName("should allow a body exactly at the limit")
  void exactBoundaryIsAllowed() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setContent(new byte[10]);
    MockHttpServletResponse response = new MockHttpServletResponse();

    new RequestBodyLimitFilter(10).doFilter(request, response, (req, res) -> {});

    assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
  }
}
