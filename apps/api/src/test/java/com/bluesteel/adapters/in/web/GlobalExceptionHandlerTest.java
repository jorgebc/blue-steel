package com.bluesteel.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.bluesteel.domain.exception.SessionSubmissionQuotaExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseStatus;

@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  @DisplayName("should return retry-later guidance when the Gemini quota is exhausted")
  void handleGeminiQuotaExceeded_returnsRetryLaterError() throws NoSuchMethodException {
    ApiResponse<Void> response =
        handler.handleGeminiQuotaExceeded(
            new GeminiQuotaExceededException(new RuntimeException("synthetic quota")));

    assertThat(response.errors())
        .containsExactly(
            ApiError.of(
                "GEMINI_QUOTA_EXCEEDED",
                "Gemini API quota was exhausted. Please try again later after it resets."));
    assertThat(
            GlobalExceptionHandler.class
                .getMethod("handleGeminiQuotaExceeded", GeminiQuotaExceededException.class)
                .getAnnotation(ResponseStatus.class)
                .value())
        .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
  }

  @Test
  @DisplayName("should return 429 and Retry-After when the daily submission quota is exhausted")
  void handleSessionSubmissionQuotaExceeded_returnsRetryAfter() {
    ResponseEntity<ApiResponse<Void>> response =
        handler.handleSessionSubmissionQuotaExceeded(
            new SessionSubmissionQuotaExceededException(10, 3600));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(response.getHeaders().getFirst("Retry-After")).isEqualTo("3600");
    assertThat(response.getBody())
        .extracting(ApiResponse::errors)
        .asList()
        .containsExactly(
            ApiError.of(
                "SESSION_DAILY_QUOTA_EXCEEDED",
                "The daily limit of 10 new sessions has been reached"));
  }
}
