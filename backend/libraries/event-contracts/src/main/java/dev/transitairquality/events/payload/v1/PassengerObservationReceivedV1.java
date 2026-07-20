package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record PassengerObservationReceivedV1(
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
        String sourceFile
) {
}
