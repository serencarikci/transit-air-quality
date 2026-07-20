package dev.transitairquality.analytics.domain.model;

import java.time.Instant;
import java.util.UUID;

/** Row projection from {@code data_quality_issues}. */
public record DataQualityIssueView(
        UUID id,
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
        String sourceFile) {
}
