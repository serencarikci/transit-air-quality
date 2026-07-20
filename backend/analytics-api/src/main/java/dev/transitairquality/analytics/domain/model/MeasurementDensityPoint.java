package dev.transitairquality.analytics.domain.model;

/** Sampling density for one vehicle/sensor/metric combination over the requested window. */
public record MeasurementDensityPoint(
        String vehicleId,
        String sensorId,
        String metric,
        long sampleCount,
        long expectedCount,
        double densityRatio) {
}
