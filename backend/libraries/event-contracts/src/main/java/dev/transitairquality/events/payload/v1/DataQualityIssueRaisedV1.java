package dev.transitairquality.events.payload.v1;

import java.time.Instant;

public record DataQualityIssueRaisedV1(
        String issueCode,
        String severity,
        String entityType,
        String entityId,
        String field,
        String observedValue,
        String expectedRule,
        String message,
        Instant eventTime,
        Instant detectedAt,
        String sourceFile
) {
}
