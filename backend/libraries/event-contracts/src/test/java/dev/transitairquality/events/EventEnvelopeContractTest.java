package dev.transitairquality.events;

import java.util.HashMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.events.payload.v1.SensorMeasurementReceivedV1;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventEnvelopeContractTest {

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void serializesRoundTrip() throws Exception {
        SensorMeasurementReceivedV1 payload = new SensorMeasurementReceivedV1(
                "evt-1",
                "27006",
                "scd30-01",
                "SCD30",
                "CO2",
                new BigDecimal("900"),
                "PPM",
                Instant.parse("2022-08-18T15:33:00Z"),
                Instant.parse("2022-08-18T15:33:01Z"),
                null,
                null,
                "synthetic_telemetry.csv",
                metadata("inventory_id", "inv-1")
        );

        EventEnvelope<SensorMeasurementReceivedV1> envelope = EventEnvelope.of(
                "SensorMeasurementReceived",
                payload.eventTime(),
                UUID.randomUUID(),
                null,
                "csv-import",
                payload
        );

        String json = mapper.writeValueAsString(envelope);
        assertThat(json).contains("\"eventType\":\"SensorMeasurementReceived\"");
        assertThat(json).contains("\"source\":\"csv-import\"");

        @SuppressWarnings("unchecked")
        EventEnvelope<Map<String, Object>> read = mapper.readValue(json, EventEnvelope.class);
        assertThat(read.eventType()).isEqualTo("SensorMeasurementReceived");
        assertThat(read.payload()).containsEntry("vehicleId", "27006");
    }

    @Test
    void rejectsInvalidVersion() {
        assertThatThrownBy(() -> new EventEnvelope<>(
                UUID.randomUUID(),
                "X",
                0,
                Instant.now(),
                Instant.now(),
                UUID.randomUUID(),
                null,
                "src",
                java.util.Collections.<String, Object>emptyMap()
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void topicNamesAreStable() {
        assertThat(TopicNames.TELEMETRY_RAW_V1).isEqualTo("transit.telemetry.raw.v1");
        assertThat(TopicNames.TELEMETRY_LATE_V1).isEqualTo("transit.telemetry.late.v1");
        assertThat(TopicNames.IMPORT_STATUS_V1).isEqualTo("transit.import.status.v1");
    }

    private static Map<String, Object> metadata(String key, Object value) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put(key, value);
        return map;
    }
}
