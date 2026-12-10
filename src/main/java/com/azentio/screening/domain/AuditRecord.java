package com.azentio.screening.domain;

import java.time.Instant;

public record AuditRecord(String paymentId, String rawName, String normalisedName, Decision decision, double score,
                          String matchedEntryId, Instant timestamp) {
}
