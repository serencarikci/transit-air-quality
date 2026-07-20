package dev.transitairquality.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PassengerObservationTest {

    @Test
    void computesOccupancyRatioWhenMissing() {
        PassengerObservation observation = PassengerObservation.builder()
                .vehicleId("27006")
                .stopId("ST-100")
                .eventTime(Instant.parse("2022-08-25T08:00:00Z"))
                .passengerRideCount(40)
                .boardingCount(5)
                .vehicleCapacity(80)
                .occupancyCount(40)
                .multiplier(new BigDecimal("1.0"))
                .sourceFile("synthetic_occupancy.csv")
                .build();

        assertThat(observation.getOccupancyRatio()).isEqualByComparingTo("0.5000");
    }

    @Test
    void returnsNullRatioWhenCapacityInvalid() {
        BigDecimal ratio = PassengerObservation.computeOccupancyRatio(10, 0);
        assertThat(ratio).isNull();
    }
}
