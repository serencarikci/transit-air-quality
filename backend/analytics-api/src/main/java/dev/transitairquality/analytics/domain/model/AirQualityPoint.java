package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** One bucketed row from {@code vehicle_air_quality_5m}. */
public record AirQualityPoint(
        Instant bucket,
        String vehicleId,
        String metric,
        Double avgValue,
        Double maxValue,
        long sampleCount) {
}
