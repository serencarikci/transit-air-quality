package dev.transitairquality.stream.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Result of a per vehicle+metric tumbling or sliding window aggregation:
 * min, max, avg, count, and (population) standard deviation.
 */
public record WindowAggregate(
        String vehicleId,
        String metric,
        Instant windowStart,
        Instant windowEnd,
        BigDecimal min,
        BigDecimal max,
        BigDecimal avg,
        BigDecimal stddev,
        long count
) implements Serializable {
}
