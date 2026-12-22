package com.bluesteel.adapters.out.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.google.genai.errors.ClientException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GeminiQuotaExceptionMapper")
class GeminiQuotaExceptionMapperTest {

  @Test
  @DisplayName("should translate HTTP 429 provider exceptions")
  void execute_http429_translatesToQuotaException() {
    ClientException providerException = new ClientException(429, "TOO_MANY_REQUESTS", "quota");

    Throwable thrown =
        catchThrowable(
            () ->
                GeminiQuotaExceptionMapper.execute(
                    () -> {
                      throw providerException;
                    }));

    assertThat(thrown).isInstanceOf(GeminiQuotaExceededException.class);
    assertThat(thrown.getCause()).isSameAs(providerException);
  }

  @Test
  @DisplayName("should translate RESOURCE_EXHAUSTED even when the HTTP status is not 429")
  void execute_resourceExhausted_translatesToQuotaException() {
    ClientException providerException = new ClientException(403, "RESOURCE_EXHAUSTED", "quota");

    Throwable thrown =
        catchThrowable(
            () ->
                GeminiQuotaExceptionMapper.execute(
                    () -> {
                      throw providerException;
                    }));

    assertThat(thrown).isInstanceOf(GeminiQuotaExceededException.class);
    assertThat(thrown.getCause()).isSameAs(providerException);
  }

  @Test
  @DisplayName("should find a provider exception wrapped by another runtime exception")
  void execute_wrappedProviderException_translatesToQuotaException() {
    ClientException providerException = new ClientException(429, "RESOURCE_EXHAUSTED", "quota");
    RuntimeException wrapper = new RuntimeException("wrapped", providerException);

    Throwable thrown =
        catchThrowable(
            () ->
                GeminiQuotaExceptionMapper.execute(
                    () -> {
                      throw wrapper;
                    }));

    assertThat(thrown).isInstanceOf(GeminiQuotaExceededException.class);
    assertThat(thrown.getCause()).isSameAs(wrapper);
  }

  @Test
  @DisplayName("should propagate unrelated provider errors unchanged")
  void execute_nonQuotaProviderException_propagatesOriginalException() {
    ClientException providerException = new ClientException(403, "PERMISSION_DENIED", "denied");

    Throwable thrown =
        catchThrowable(
            () ->
                GeminiQuotaExceptionMapper.execute(
                    () -> {
                      throw providerException;
                    }));

    assertThat(thrown).isSameAs(providerException);
  }
}
