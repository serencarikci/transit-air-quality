package dev.transitairquality.stream.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Internal pipeline representation of a passenger/occupancy observation.
 */
public record PassengerRecord(
        String vehicleId,
        String stopId,
        String tripId,
        Instant eventTime,
        Integer passengerRideCount,
        Integer boardingCount,
        Integer alightingCount,
        Integer vehicleCapacity,
        Integer occupancyCount,
        BigDecimal occupancyRatio,
        BigDecimal multiplier,
        String sourceFile,
        String qualityStatus
) implements Serializable {

    public PassengerRecord withQualityStatus(String newStatus) {
        return new PassengerRecord(
                vehicleId, stopId, tripId, eventTime, passengerRideCount, boardingCount,
                alightingCount, vehicleCapacity, occupancyCount, occupancyRatio, multiplier,
                sourceFile, newStatus
        );
    }
}
