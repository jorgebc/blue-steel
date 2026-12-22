package com.bluesteel.adapters.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Rejects oversized request bodies before controller deserialization. */
@Component
public class RequestBodyLimitFilter extends OncePerRequestFilter {

  private final long maxBytes;

  public RequestBodyLimitFilter(@Value("${web.request-body.max-bytes:1048576}") long maxBytes) {
    if (maxBytes < 1) {
      throw new IllegalArgumentException("web.request-body.max-bytes must be positive");
    }
    this.maxBytes = maxBytes;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (request.getContentLengthLong() > maxBytes) {
      writeTooLarge(response);
      return;
    }

    try {
      filterChain.doFilter(
          new HttpServletRequestWrapper(request) {
            @Override
            public ServletInputStream getInputStream() throws IOException {
              return new CountingInputStream(super.getInputStream(), maxBytes);
            }
          },
          response);
    } catch (RequestBodyTooLargeException ex) {
      writeTooLarge(response);
    }
  }

  private void writeTooLarge(HttpServletResponse response) throws IOException {
    if (response.isCommitted()) {
      return;
    }
    response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
    response.setContentType("application/json");
    response
        .getWriter()
        .write(
            """
            {"errors":[{"code":"REQUEST_BODY_TOO_LARGE","message":"Request body is too large","field":null}]}
            """);
  }

  private static final class CountingInputStream extends ServletInputStream {
    private final ServletInputStream delegate;
    private final long maxBytes;
    private long count;

    private CountingInputStream(ServletInputStream delegate, long maxBytes) {
      this.delegate = delegate;
      this.maxBytes = maxBytes;
    }

    @Override
    public int read() throws IOException {
      int value = delegate.read();
      if (value >= 0) {
        countAndCheck(1);
      }
      return value;
    }

    @Override
    public int read(byte[] bytes, int off, int len) throws IOException {
      int read = delegate.read(bytes, off, len);
      if (read > 0) {
        countAndCheck(read);
      }
      return read;
    }

    @Override
    public boolean isFinished() {
      return delegate.isFinished();
    }

    @Override
    public boolean isReady() {
      return delegate.isReady();
    }

    @Override
    public void setReadListener(ReadListener readListener) {
      delegate.setReadListener(readListener);
    }

    private void countAndCheck(int bytes) throws RequestBodyTooLargeException {
      count += bytes;
      if (count > maxBytes) {
        throw new RequestBodyTooLargeException();
      }
    }
  }

  private static final class RequestBodyTooLargeException extends IOException {}
}
