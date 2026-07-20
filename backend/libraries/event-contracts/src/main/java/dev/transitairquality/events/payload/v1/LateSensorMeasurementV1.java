package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record LateSensorMeasurementV1(
        String eventId,
        String vehicleId,
        String sensorId,
        String metric,
        Instant eventTime,
        Instant watermark,
        BigDecimal numericValue
) {
}
