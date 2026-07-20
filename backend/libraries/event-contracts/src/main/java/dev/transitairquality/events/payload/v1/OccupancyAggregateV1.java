package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record OccupancyAggregateV1(
        String vehicleId,
        Instant windowStart,
        Instant windowEnd,
        BigDecimal avgOccupancyRatio,
        Integer maxOccupancyCount,
        long observationCount,
        boolean alertTriggered
) {
}
