package com.bluesteel.adapters.out.ai;

import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.exception.StaleSessionAttemptException;
import com.bluesteel.domain.session.Session;

final class SessionAttemptHeartbeat {

  private SessionAttemptHeartbeat() {}

  static void beforeProviderCall(SessionRepository sessionRepository, Session session) {
    if (session.attemptId() == null
        || sessionRepository.heartbeatProcessingAttempt(session.id(), session.attemptId()) != 1) {
      throw new StaleSessionAttemptException();
    }
  }
}
