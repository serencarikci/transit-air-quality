package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record PassengerObservationValidatedV1(
        String vehicleId,
        String stopId,
        String tripId,
        Instant eventTime,
        Integer occupancyCount,
        BigDecimal occupancyRatio,
        String qualityStatus
) {
}
