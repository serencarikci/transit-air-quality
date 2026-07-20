package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record AirQualityAggregateV1(
        String vehicleId,
        Instant windowStart,
        Instant windowEnd,
        String metric,
        BigDecimal min,
        BigDecimal max,
        BigDecimal avg,
        BigDecimal stddev,
        long count,
        BigDecimal airQualityRiskScore,
        String riskLevel
) {
}
