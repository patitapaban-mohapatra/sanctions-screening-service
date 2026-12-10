package com.azentio.screening.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ScreenResponse(
        String paymentId,
        Decision decision,
        double score,
        String matchedEntryId,
        String matchedName,
        String reason,
        String explanation
) {
    public ScreenResponse(
            String paymentId,
            Decision decision,
            double score,
            String matchedEntryId,
            String matchedName,
            String reason
    ) {
        this(paymentId, decision, score, matchedEntryId, matchedName, reason, null);
    }
}