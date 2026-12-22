package com.bluesteel.adapters.out.ai;

import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.google.genai.errors.ApiException;
import java.util.function.Supplier;

final class GeminiQuotaExceptionMapper {

  private GeminiQuotaExceptionMapper() {}

  static <T> T execute(Supplier<T> operation) {
    try {
      return operation.get();
    } catch (RuntimeException exception) {
      if (isQuotaExceeded(exception)) {
        throw new GeminiQuotaExceededException(exception);
      }
      throw exception;
    }
  }

  private static boolean isQuotaExceeded(Throwable exception) {
    for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
      if (cause instanceof ApiException apiException
          && (apiException.code() == 429
              || "RESOURCE_EXHAUSTED".equalsIgnoreCase(apiException.status()))) {
        return true;
      }
    }
    return false;
  }
}
