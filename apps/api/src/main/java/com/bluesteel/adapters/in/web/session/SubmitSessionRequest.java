package com.bluesteel.adapters.in.web.session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for submitting a new session narrative. */
public record SubmitSessionRequest(
    @NotBlank
        @Size(
            max = 32_000,
            message =
                "Summary must be 32,000 characters or fewer (approximately 8,000 estimated tokens). "
                    + "Split longer notes into multiple sessions.")
        String summaryText) {}
