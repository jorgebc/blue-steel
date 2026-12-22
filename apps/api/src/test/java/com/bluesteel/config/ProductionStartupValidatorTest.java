package com.bluesteel.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ProductionStartupValidator")
class ProductionStartupValidatorTest {

  @Test
  @DisplayName("should accept production secrets with the minimum lengths")
  void validSecretsPass() {
    ProductionStartupValidator validator =
        new ProductionStartupValidator("12345678901234567890123456789012", "123456789012");
    assertThatCode(validator::validate).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("should reject a JWT secret shorter than 32 bytes")
  void shortJwtSecretFailsWithoutPrintingValue() {
    ProductionStartupValidator validator =
        new ProductionStartupValidator("too-short", "123456789012");
    assertThatThrownBy(validator::validate)
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("JWT_SECRET must be at least 32 bytes")
        .hasMessageNotContaining("too-short");
  }

  @Test
  @DisplayName("should reject an admin password shorter than 12 characters")
  void shortAdminPasswordFailsWithoutPrintingValue() {
    ProductionStartupValidator validator =
        new ProductionStartupValidator("12345678901234567890123456789012", "too-short");
    assertThatThrownBy(validator::validate)
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("ADMIN_PASSWORD must be at least 12 characters")
        .hasMessageNotContaining("too-short");
  }
}
