package com.bluesteel.domain.session;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SessionFailurePolicy")
class SessionFailurePolicyTest {

  @Test
  @DisplayName("should allow retry for transient, unknown, and missing failure codes below the cap")
  void isRetryable_unknownOrMissingFailureCodeBelowCap_returnsTrue() {
    assertThat(SessionFailurePolicy.isRetryable("PIPELINE_TIMEOUT", 1)).isTrue();
    assertThat(SessionFailurePolicy.isRetryable("GEMINI_QUOTA_EXCEEDED", 1)).isTrue();
    assertThat(SessionFailurePolicy.isRetryable("UNMAPPED_FAILURE", 1)).isTrue();
    assertThat(SessionFailurePolicy.isRetryable(null, 1)).isTrue();
  }

  @Test
  @DisplayName("should reject known permanent failures and retry after three manual retries")
  void isRetryable_permanentOrAtCap_returnsFalse() {
    assertThat(SessionFailurePolicy.isRetryable("INVALID_INPUT", 1)).isFalse();
    assertThat(SessionFailurePolicy.isRetryable("CONFIGURATION_ERROR", 1)).isFalse();
    assertThat(SessionFailurePolicy.isRetryable("LLM_OUTPUT_TRUNCATED", 1)).isFalse();
    assertThat(SessionFailurePolicy.isRetryable("PIPELINE_TIMEOUT", 3)).isTrue();
    assertThat(SessionFailurePolicy.isRetryable("PIPELINE_TIMEOUT", 4)).isFalse();
  }

  @Test
  @DisplayName("should replace unrecognized failure details with safe codes")
  void safeFailureCode_unknownCode_returnsGenericCode() {
    assertThat(SessionFailurePolicy.safeFailureCode("EXTRACTION_FAILED"))
        .isEqualTo("EXTRACTION_FAILED");
    assertThat(SessionFailurePolicy.safeFailureCode("GEMINI_QUOTA_EXCEEDED"))
        .isEqualTo("GEMINI_QUOTA_EXCEEDED");
    assertThat(SessionFailurePolicy.safeFailureCode("provider exception with private text"))
        .isEqualTo("UNKNOWN_FAILURE");
  }

  @Test
  @DisplayName("should replace unrecognized failure stages with a safe value")
  void safeFailureStage_unknownStage_returnsGenericStage() {
    assertThat(SessionFailurePolicy.safeFailureStage("EXTRACTION")).isEqualTo("EXTRACTION");
    assertThat(SessionFailurePolicy.safeFailureStage("raw narrative snippet")).isEqualTo("UNKNOWN");
  }
}
