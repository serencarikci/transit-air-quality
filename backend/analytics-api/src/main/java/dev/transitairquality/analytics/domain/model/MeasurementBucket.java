package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** One bucketed row from {@code sensor_measurements_1m/5m/1h}. */
public record MeasurementBucket(
        Instant bucket,
        String vehicleId,
        String sensorId,
        String metric,
        Double minValue,
        Double maxValue,
        Double avgValue,
        Double stddevValue,
        long sampleCount) {
}
