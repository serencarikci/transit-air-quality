package dev.transitairquality.fixtures;

import dev.transitairquality.domain.enums.MeasurementUnit;
import dev.transitairquality.domain.enums.MetricType;
import dev.transitairquality.domain.enums.QualityStatus;
import dev.transitairquality.domain.enums.SensorModel;
import dev.transitairquality.domain.model.PassengerObservation;
import dev.transitairquality.domain.model.SensorMeasurement;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Synthetic (anonymized) fixture factory for tests.
 */
public final class SyntheticFixtures {

    public static final String SAMPLE_VEHICLE_ID = "27006";
    public static final String SAMPLE_SENSOR_ID = "scd30-syn-01";
    public static final Instant SAMPLE_EVENT_TIME = Instant.parse("2022-08-18T15:33:00Z");

    private SyntheticFixtures() {
    }

    public static SensorMeasurement co2Measurement() {
        return SensorMeasurement.builder()
                .eventId("synthetic-evt-co2-1")
                .vehicleId(SAMPLE_VEHICLE_ID)
                .sensorId(SAMPLE_SENSOR_ID)
                .sensorModel(SensorModel.SCD30)
                .metric(MetricType.CO2)
                .numericValue(new BigDecimal("845.0"))
                .unit(MeasurementUnit.PPM)
                .eventTime(SAMPLE_EVENT_TIME)
                .ingestedAt(SAMPLE_EVENT_TIME.plusSeconds(1))
                .qualityStatus(QualityStatus.VALID)
                .sourceFile("synthetic_iot_telemetry_metrics.csv")
                .putMetadata("dataset", "synthetic")
                .build();
    }

    public static PassengerObservation occupancyObservation() {
        return PassengerObservation.builder()
                .vehicleId(SAMPLE_VEHICLE_ID)
                .stopId("ST-SYN-100")
                .tripId("TRIP-SYN-1")
                .eventTime(Instant.parse("2022-08-25T08:15:00Z"))
                .passengerRideCount(32)
                .boardingCount(4)
                .alightingCount(2)
                .vehicleCapacity(80)
                .occupancyCount(32)
                .multiplier(BigDecimal.ONE)
                .sourceFile("synthetic_bus_stop_ride_total.csv")
                .build();
    }
}
