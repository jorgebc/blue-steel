package com.bluesteel.domain.session;

import java.util.Set;

/** Defines safe failure codes and bounded manual retry eligibility for ingestion attempts. */
public final class SessionFailurePolicy {

  public static final int MAX_ATTEMPTS = 4;

  private static final Set<String> NON_RETRYABLE_CODES =
      Set.of("INVALID_INPUT", "CONFIGURATION_ERROR", "LLM_OUTPUT_TRUNCATED");
  private static final Set<String> SAFE_FAILURE_CODES =
      Set.of(
          "EXTRACTION_FAILED",
          "ENTITY_RESOLUTION_FAILED",
          "CONFLICT_DETECTION_FAILED",
          "DIFF_GENERATION_FAILED",
          "PIPELINE_TIMEOUT",
          "PIPELINE_INTERRUPTED",
          "PIPELINE_DISPATCH_FAILED",
          "GEMINI_QUOTA_EXCEEDED",
          "INVALID_INPUT",
          "CONFIGURATION_ERROR",
          "LLM_OUTPUT_TRUNCATED");
  private static final Set<String> SAFE_FAILURE_STAGES =
      Set.of(
          "EXTRACTION",
          "ENTITY_RESOLUTION",
          "CONFLICT_DETECTION",
          "DIFF_GENERATION",
          "RECOVERY",
          "PIPELINE_DISPATCH",
          "DISPATCH",
          "UNKNOWN");

  private SessionFailurePolicy() {}

  /** Unknown codes remain manually retryable, but only within the total-attempt cap. */
  public static boolean isRetryable(String failureCode, int attemptCount) {
    return attemptCount < MAX_ATTEMPTS
        && (failureCode == null || !NON_RETRYABLE_CODES.contains(failureCode));
  }

  /** Hides unrecognized persisted details from API responses while preserving retry eligibility. */
  public static String safeFailureCode(String failureCode) {
    if (failureCode == null || SAFE_FAILURE_CODES.contains(failureCode)) {
      return failureCode;
    }
    return "UNKNOWN_FAILURE";
  }

  /** Returns only stable stage values to API callers. */
  public static String safeFailureStage(String failureStage) {
    if (failureStage == null || SAFE_FAILURE_STAGES.contains(failureStage)) {
      return failureStage;
    }
    return "UNKNOWN";
  }
}
