package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** Platform KPI snapshot for {@code GET /analytics/overview}. */
public record AnalyticsOverview(
        Instant from,
        Instant to,
        long activeVehicles,
        long activeSensors,
        long totalMeasurements,
        long openAlerts,
        long criticalAlerts,
        Double avgAirQualityScore,
        Double avgOccupancyRatio,
        long dataQualityIssues) {
}
