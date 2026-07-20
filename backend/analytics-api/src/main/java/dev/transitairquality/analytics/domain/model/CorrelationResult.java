package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** Cross-metric Pearson correlation for {@code GET /analytics/correlation}. */
public record CorrelationResult(
        String metricA,
        String metricB,
        String vehicleId,
        Instant from,
        Instant to,
        Double coefficient,
        long sampleSize) {
}
