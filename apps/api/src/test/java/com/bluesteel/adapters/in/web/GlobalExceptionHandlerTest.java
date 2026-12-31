package com.bluesteel.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.bluesteel.domain.exception.EmailDeliveryException;
import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.bluesteel.domain.exception.QueryOutputTruncatedException;
import com.bluesteel.domain.exception.SessionSubmissionQuotaExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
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

  @Test
  @DisplayName("should return a user-friendly 502 for truncated query output")
  void handleQueryOutputTruncated_returnsDedicatedGatewayError() throws NoSuchMethodException {
    ApiResponse<Void> response =
        handler.handleQueryOutputTruncated(new QueryOutputTruncatedException());

    assertThat(response.errors())
        .containsExactly(
            ApiError.of(
                "QUERY_OUTPUT_TRUNCATED",
                "The answer was too long to complete. Please try a shorter or more focused question."));
    assertThat(
            GlobalExceptionHandler.class
                .getMethod("handleQueryOutputTruncated", QueryOutputTruncatedException.class)
                .getAnnotation(ResponseStatus.class)
                .value())
        .isEqualTo(HttpStatus.BAD_GATEWAY);
  }

  @Test
  @DisplayName("should log only exception class without throwable on email delivery failure")
  void handleEmailDelivery_logsExceptionTypeWithoutThrowable() {
    Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    ApiResponse<Void> response;
    try {
      response =
          handler.handleEmailDelivery(
              new EmailDeliveryException(
                  "secret-email-detail", new RuntimeException("provider-key-leak")));
    } finally {
      logger.detachAppender(appender);
    }

    assertThat(response.errors())
        .containsExactly(
            ApiError.of("EMAIL_DELIVERY_FAILED", "Could not send the email. Please try again."));
    assertThat(appender.list).hasSize(1);
    ILoggingEvent event = appender.list.getFirst();
    assertThat(event.getLevel()).isEqualTo(Level.ERROR);
    assertThat(event.getThrowableProxy()).isNull();
    assertThat(event.getFormattedMessage())
        .contains(EmailDeliveryException.class.getName())
        .doesNotContain("secret-email-detail")
        .doesNotContain("provider-key-leak");
  }
}
