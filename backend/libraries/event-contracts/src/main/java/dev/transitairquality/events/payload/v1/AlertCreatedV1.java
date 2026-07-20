package dev.transitairquality.events.payload.v1;

import java.time.Instant;

public record AlertCreatedV1(
        String alertId,
        String alertType,
        String severity,
        String vehicleId,
        String sensorId,
        String title,
        String message,
        Instant raisedAt
) {
}
