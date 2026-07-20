package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.MeasurementUnit;
import dev.transitairquality.domain.enums.MetricType;
import dev.transitairquality.domain.enums.QualityStatus;
import dev.transitairquality.domain.enums.SensorModel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SensorMeasurementTest {

    @Test
    void buildsValidMeasurement() {
        Instant eventTime = Instant.parse("2022-08-18T15:33:00Z");
        SensorMeasurement measurement = SensorMeasurement.builder()
                .eventId("evt-1")
                .vehicleId("27006")
                .sensorId("scd30-01")
                .sensorModel(SensorModel.SCD30)
                .metric(MetricType.CO2)
                .numericValue(new BigDecimal("812.5"))
                .unit(MeasurementUnit.PPM)
                .eventTime(eventTime)
                .ingestedAt(eventTime.plusSeconds(2))
                .qualityStatus(QualityStatus.VALID)
                .sourceFile("synthetic_telemetry.csv")
                .putMetadata("template_id", "T1")
                .build();

        assertThat(measurement.getVehicleId()).isEqualTo("27006");
        assertThat(measurement.getNumericValue()).isEqualByComparingTo("812.5");
        assertThat(measurement.getMetadata()).containsEntry("template_id", "T1");
    }

    @Test
    void rejectsBlankSensorId() {
        assertThatThrownBy(() -> SensorMeasurement.builder()
                .eventId("evt-1")
                .vehicleId("27006")
                .sensorId(" ")
                .sensorModel(SensorModel.SCD30)
                .metric(MetricType.CO2)
                .numericValue(BigDecimal.ONE)
                .unit(MeasurementUnit.PPM)
                .eventTime(Instant.parse("2022-08-18T15:33:00Z"))
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sensorId");
    }

    @Test
    void withQualityStatusCreatesCopy() {
        SensorMeasurement original = SensorMeasurement.builder()
                .eventId("evt-1")
                .vehicleId("27006")
                .sensorId("scd30-01")
                .sensorModel(SensorModel.SCD30)
                .metric(MetricType.CO2)
                .numericValue(BigDecimal.TEN)
                .unit(MeasurementUnit.PPM)
                .eventTime(Instant.parse("2022-08-18T15:33:00Z"))
                .build();

        SensorMeasurement updated = original.withQualityStatus(QualityStatus.LATE);
        assertThat(updated.getQualityStatus()).isEqualTo(QualityStatus.LATE);
        assertThat(original.getQualityStatus()).isEqualTo(QualityStatus.VALID);
        assertThat(updated.getEventId()).isEqualTo(original.getEventId());
    }
}
