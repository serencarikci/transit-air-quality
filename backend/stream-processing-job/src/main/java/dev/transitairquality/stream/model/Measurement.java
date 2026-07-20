package dev.transitairquality.stream.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/**
 * Internal pipeline representation of a sensor measurement.
 *
 * <p>Carries both the raw (as-received) value/unit and the normalized value/unit once
 * {@code NormalizeMeasurementFunction} has run. {@code normalizedValue}/{@code normalizedUnit}
 * are {@code null} until normalization happens.
 */
public record Measurement(
        String eventId,
        String vehicleId,
        String sensorId,
        String sensorModel,
        String metric,
        BigDecimal rawValue,
        String rawUnit,
        BigDecimal normalizedValue,
        String normalizedUnit,
        Instant eventTime,
        Instant ingestedAt,
        BigDecimal latitude,
        BigDecimal longitude,
        String qualityStatus,
        String sourceFile,
        Map<String, Object> metadata
) implements Serializable {

    public Measurement withNormalized(BigDecimal normalizedValue, String normalizedUnit) {
        return new Measurement(
                eventId, vehicleId, sensorId, sensorModel, metric,
                rawValue, rawUnit, normalizedValue, normalizedUnit,
                eventTime, ingestedAt, latitude, longitude, qualityStatus, sourceFile, metadata
        );
    }

    public Measurement withQualityStatus(String newStatus) {
        return new Measurement(
                eventId, vehicleId, sensorId, sensorModel, metric,
                rawValue, rawUnit, normalizedValue, normalizedUnit,
                eventTime, ingestedAt, latitude, longitude, newStatus, sourceFile, metadata
        );
    }

    /** The effective value for aggregation: normalized value if present, else the raw value. */
    public BigDecimal effectiveValue() {
        return normalizedValue != null ? normalizedValue : rawValue;
    }

    public String effectiveUnit() {
        return normalizedUnit != null ? normalizedUnit : rawUnit;
    }
}
