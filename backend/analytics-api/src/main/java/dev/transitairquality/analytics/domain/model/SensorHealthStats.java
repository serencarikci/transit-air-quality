package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** Raw statistics used to derive a sensor's {@link ScoreBreakdown} health score. */
public record SensorHealthStats(
        long totalRows,
        long validRows,
        Instant lastSeenAt,
        Double avgValue,
        Double stddevValue) {
}
