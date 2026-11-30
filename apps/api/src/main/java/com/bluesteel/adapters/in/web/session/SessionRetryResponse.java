package com.bluesteel.adapters.in.web.session;

import com.bluesteel.domain.session.SessionStatus;
import java.util.UUID;

/** Response for an accepted manual retry; the internal attempt UUID is never exposed. */
public record SessionRetryResponse(UUID sessionId, SessionStatus status, int attemptCount) {}
