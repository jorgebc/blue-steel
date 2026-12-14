package com.bluesteel.application.model.session;

import com.bluesteel.domain.session.SessionStatus;
import java.util.UUID;

/** Result of claiming a manual retry attempt. */
public record RetrySessionResult(UUID sessionId, SessionStatus status, int attemptCount) {}
