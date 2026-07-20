package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** A silence gap detected for a sensor: no measurement received between two timestamps. */
public record MissingDataGap(
        String sensorId,
        String vehicleId,
        Instant lastSeenAt,
        Instant gapStart,
        Instant gapEnd,
        long gapSeconds) {
}
