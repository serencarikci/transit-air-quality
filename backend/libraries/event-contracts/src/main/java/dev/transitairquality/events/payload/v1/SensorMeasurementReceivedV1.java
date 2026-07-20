package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record SensorMeasurementReceivedV1(
        String eventId,
        String vehicleId,
        String sensorId,
        String sensorModel,
        String metric,
        BigDecimal numericValue,
        String unit,
        Instant eventTime,
        Instant ingestedAt,
        BigDecimal latitude,
        BigDecimal longitude,
        String sourceFile,
        Map<String, Object> metadata
) {
}
