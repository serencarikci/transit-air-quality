package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record SensorMeasurementValidatedV1(
        String eventId,
        String vehicleId,
        String sensorId,
        String sensorModel,
        String metric,
        BigDecimal numericValue,
        String unit,
        Instant eventTime,
        String qualityStatus,
        Map<String, Object> metadata
) {
}
