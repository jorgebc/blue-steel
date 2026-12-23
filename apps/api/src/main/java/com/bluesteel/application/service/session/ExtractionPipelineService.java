package com.bluesteel.application.service.session;

import com.bluesteel.application.model.ingestion.ExtractionResult;
import com.bluesteel.application.port.out.ingestion.NarrativeExtractionPort;
import com.bluesteel.domain.exception.StaleSessionAttemptException;
import com.bluesteel.domain.session.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

/**
 * Orchestrates the extraction stage: transitions the session to {@code PROCESSING}, populates MDC
 * for cost logging (LOG-01), delegates to {@link NarrativeExtractionPort}, and handles failures by
 * marking the session {@code FAILED} before rethrowing (D-074).
 */
@Service
public class ExtractionPipelineService {

  private static final Logger log = LoggerFactory.getLogger(ExtractionPipelineService.class);

  private final NarrativeExtractionPort narrativeExtractionPort;

  public ExtractionPipelineService(NarrativeExtractionPort narrativeExtractionPort) {
    this.narrativeExtractionPort = narrativeExtractionPort;
  }

  /**
   * Runs the extraction stage. Transitions the session to {@code PROCESSING} on entry and returns
   * the {@link ExtractionResult} on success. The event listener records failures and is the single
   * failure-persistence owner.
   */
  public ExtractionResult run(Session session, String rawSummaryText, String contentLanguage) {
    log.info("Starting extraction stage session_id={}", session.id());
    if (session.attemptId() == null) {
      throw new StaleSessionAttemptException();
    }

    MDC.put("session_id", session.id().toString());
    MDC.put("user_id", session.ownerId().toString());
    try {
      ExtractionResult result =
          narrativeExtractionPort.extract(rawSummaryText, contentLanguage, session);
      log.info("Extraction complete session_id={}", session.id());
      return result;
    } catch (Exception e) {
      log.error(
          "Extraction failed session_id={} exception_type={}",
          session.id(),
          e.getClass().getName());
      throw e;
    } finally {
      MDC.remove("session_id");
      MDC.remove("user_id");
    }
  }
}
