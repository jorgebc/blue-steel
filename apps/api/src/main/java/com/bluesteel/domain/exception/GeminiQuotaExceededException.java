package com.bluesteel.domain.exception;

/** Thrown when the Gemini Developer API reports exhausted quota or rate limits. */
public class GeminiQuotaExceededException extends RuntimeException {

  public GeminiQuotaExceededException(Throwable cause) {
    super("Gemini API quota was exhausted", cause);
  }
}
