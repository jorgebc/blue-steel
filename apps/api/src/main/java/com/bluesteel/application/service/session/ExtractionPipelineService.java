package com.bluesteel.application.service.session;

import com.bluesteel.application.model.ingestion.ExtractionResult;
import com.bluesteel.application.port.out.ingestion.NarrativeExtractionPort;
import com.bluesteel.application.port.out.session.SessionRepository;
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
  private final SessionRepository sessionRepository;

  public ExtractionPipelineService(
      NarrativeExtractionPort narrativeExtractionPort, SessionRepository sessionRepository) {
    this.narrativeExtractionPort = narrativeExtractionPort;
    this.sessionRepository = sessionRepository;
  }

  /**
   * Runs the extraction stage. Transitions the session to {@code PROCESSING} on entry and returns
   * the {@link ExtractionResult} on success. The event listener records failures and is the single
   * failure-persistence owner.
   */
  public ExtractionResult run(Session session, String rawSummaryText, String contentLanguage) {
    log.info("Starting extraction stage session_id={}", session.id());
    if (session.attemptId() == null) {
      session.startProcessing();
      sessionRepository.save(session);
    } else {
      int updated = sessionRepository.saveProcessingAttempt(session.id(), session.attemptId());
      if (updated != 1) {
        throw new IllegalStateException("Session processing write was stale or deleted");
      }
    }

    MDC.put("session_id", session.id().toString());
    MDC.put("user_id", session.ownerId().toString());
    try {
      ExtractionResult result = narrativeExtractionPort.extract(rawSummaryText, contentLanguage);
      log.info("Extraction complete session_id={}", session.id());
      return result;
    } catch (Exception e) {
      log.error("Extraction failed session_id={}", session.id(), e);
      throw e;
    } finally {
      MDC.remove("session_id");
      MDC.remove("user_id");
    }
  }
}
