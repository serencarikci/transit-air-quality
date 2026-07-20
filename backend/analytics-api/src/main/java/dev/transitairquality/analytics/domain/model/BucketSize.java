package dev.transitairquality.analytics.domain.model;

import dev.transitairquality.analytics.domain.InvalidBucketException;

import java.time.Duration;

/**
 * Supported continuous-aggregate granularities. Backed by the TimescaleDB materialized views
 * created in {@code infrastructure/postgres/migrations/V3__continuous_aggregates.sql}.
 */
public enum BucketSize {
    ONE_MINUTE("1m", "sensor_measurements_1m", Duration.ofMinutes(1)),
    FIVE_MINUTES("5m", "sensor_measurements_5m", Duration.ofMinutes(5)),
    ONE_HOUR("1h", "sensor_measurements_1h", Duration.ofHours(1));

    private final String param;
    private final String measurementView;
    private final Duration duration;

    BucketSize(String param, String measurementView, Duration duration) {
        this.param = param;
        this.measurementView = measurementView;
        this.duration = duration;
    }

    public String param() {
        return param;
    }

    public String measurementView() {
        return measurementView;
    }

    public Duration duration() {
        return duration;
    }

    public static BucketSize fromParam(String raw) {
        if (raw == null || raw.isBlank()) {
            return FIVE_MINUTES;
        }
        for (BucketSize value : values()) {
            if (value.param.equalsIgnoreCase(raw.trim())) {
                return value;
            }
        }
        throw new InvalidBucketException(raw);
    }
}
