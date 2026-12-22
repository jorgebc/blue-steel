package com.bluesteel.config;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Fail-fast secret validation for the production profile. */
@Configuration
@Profile("prod")
public class ProductionStartupValidator {

  private final byte[] jwtSecretBytes;
  private final int adminPasswordLength;

  public ProductionStartupValidator(
      @Value("${jwt.secret:}") String jwtSecret,
      @Value("${admin.password:}") String adminPassword) {
    this.jwtSecretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
    this.adminPasswordLength = adminPassword.length();
  }

  @PostConstruct
  void validate() {
    if (jwtSecretBytes.length < 32) {
      throw new IllegalStateException("JWT_SECRET must be at least 32 bytes");
    }
    if (adminPasswordLength < 12) {
      throw new IllegalStateException("ADMIN_PASSWORD must be at least 12 characters");
    }
  }
}
