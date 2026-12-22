package com.bluesteel.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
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
}
