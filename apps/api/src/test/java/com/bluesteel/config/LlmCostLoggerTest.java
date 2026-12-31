package com.bluesteel.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.bluesteel.application.port.out.cost.LlmCostAccountingPort;
import com.bluesteel.domain.exception.CostCapExceededException;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("LLM cost logger")
class LlmCostLoggerTest {

  @Mock private LlmCostAccountingPort costAccounting;

  @Test
  @DisplayName("should block a provider operation when the shared daily cap is reached")
  void assertWithinDailyCap_costAtCap_throwsBeforeProviderCall() {
    when(costAccounting.currentDailyCostUsd()).thenReturn(1.0);
    LlmCostLogger costLogger = new LlmCostLogger(costAccounting, 1.0);

    assertThatThrownBy(costLogger::assertWithinDailyCap)
        .isInstanceOf(CostCapExceededException.class);

    verify(costAccounting).currentDailyCostUsd();
    verifyNoMoreInteractions(costAccounting);
  }

  @Test
  @DisplayName("should accumulate one estimate for a provider attempt")
  void logLlmCall_recordsEstimatedAttemptCost() {
    LlmCostLogger costLogger = new LlmCostLogger(costAccounting, 1.0);

    costLogger.logLlmCall("embedding", 100, 0, Instant.now());

    verify(costAccounting).record(0.00003);
  }
}
