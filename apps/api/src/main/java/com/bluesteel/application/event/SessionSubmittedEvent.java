package com.bluesteel.application.event;

import java.util.UUID;

/** Published after a session attempt is ready for ingestion. */
public record SessionSubmittedEvent(
    UUID sessionId, UUID campaignId, UUID attemptId, boolean attemptAlreadyClaimed) {
  public SessionSubmittedEvent(UUID sessionId, UUID campaignId, UUID attemptId) {
    this(sessionId, campaignId, attemptId, false);
  }

  public SessionSubmittedEvent(UUID sessionId, UUID campaignId) {
    this(sessionId, campaignId, UUID.randomUUID(), false);
  }
}
