package dev.transitairquality.analytics.domain.model;

import java.time.Instant;

/** One bucketed row from {@code vehicle_occupancy_5m}. */
public record OccupancyPoint(
        Instant bucket,
        String vehicleId,
        Double avgOccupancyRatio,
        Integer maxOccupancyCount,
        long observationCount) {
}
