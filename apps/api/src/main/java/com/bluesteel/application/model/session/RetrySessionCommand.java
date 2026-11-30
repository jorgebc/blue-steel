package com.bluesteel.application.model.session;

import java.util.UUID;

/** Caller and campaign context for retrying a failed session. */
public record RetrySessionCommand(UUID sessionId, UUID callerId, UUID campaignId) {}
