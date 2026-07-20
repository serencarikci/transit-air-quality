package dev.transitairquality.stream.function;

import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.events.payload.v1.DataQualityIssueRaisedV1;
import dev.transitairquality.events.payload.v1.PassengerObservationReceivedV1;
import dev.transitairquality.stream.model.PassengerRecord;
import dev.transitairquality.stream.serde.EnvelopeCodec;
import org.apache.flink.streaming.api.functions.ProcessFunction;
import org.apache.flink.util.Collector;
import org.apache.flink.util.OutputTag;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Parses and validates raw {@code EventEnvelope<PassengerObservationReceivedV1>} JSON records
 * from {@code transit.passenger.raw.v1}. Mirrors {@link ValidateMeasurementFunction} but for the
 * occupancy pipeline; there is no {@code eventId} on this payload so no dedup stage exists here.
 */
public class ValidatePassengerFunction extends ProcessFunction<String, PassengerRecord> {

    public static final OutputTag<DataQualityIssueRaisedV1> INVALID_TAG =
            new OutputTag<>("invalid-passenger") {};

    private final EnvelopeCodec codec = new EnvelopeCodec();

    @Override
    public void processElement(String raw, ProcessFunction<String, PassengerRecord>.Context ctx, Collector<PassengerRecord> out) {
        EventEnvelope<PassengerObservationReceivedV1> envelope;
        try {
            envelope = codec.decode(raw, PassengerObservationReceivedV1.class);
        } catch (Exception e) {
            ctx.output(INVALID_TAG, issue(
                    "MALFORMED_JSON", "CRITICAL", "PassengerObservation", null, null, raw,
                    "must be a valid EventEnvelope<PassengerObservationReceivedV1> JSON document",
                    "Failed to parse raw passenger payload: " + e.getMessage(), null
            ));
            return;
        }

        PassengerObservationReceivedV1 payload = envelope.payload();
        String missingField = firstMissingField(payload);
        if (missingField != null) {
            ctx.output(INVALID_TAG, issue(
                    "MISSING_REQUIRED_FIELD", "HIGH", "PassengerObservation",
                    payload.vehicleId(), missingField, String.valueOf(fieldValue(payload, missingField)),
                    missingField + " must not be null/blank",
                    "Rejected passenger event on vehicle " + payload.vehicleId() + ": missing " + missingField,
                    payload.eventTime()
            ));
            return;
        }

        String qualityStatus = isPlausible(payload) ? "VALID" : "SUSPECT";

        out.collect(new PassengerRecord(
                payload.vehicleId(),
                payload.stopId(),
                payload.tripId(),
                payload.eventTime(),
                payload.passengerRideCount(),
                payload.boardingCount(),
                payload.alightingCount(),
                payload.vehicleCapacity(),
                payload.occupancyCount(),
                payload.occupancyRatio(),
                payload.multiplier(),
                payload.sourceFile(),
                qualityStatus
        ));
    }

    private static String firstMissingField(PassengerObservationReceivedV1 payload) {
        if (isBlank(payload.vehicleId())) {
            return "vehicleId";
        }
        if (isBlank(payload.stopId())) {
            return "stopId";
        }
        if (payload.eventTime() == null) {
            return "eventTime";
        }
        return null;
    }

    private static Object fieldValue(PassengerObservationReceivedV1 payload, String field) {
        return switch (field) {
            case "vehicleId" -> payload.vehicleId();
            case "stopId" -> payload.stopId();
            case "eventTime" -> payload.eventTime();
            default -> null;
        };
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean isPlausible(PassengerObservationReceivedV1 payload) {
        if (payload.occupancyCount() != null && payload.occupancyCount() < 0) {
            return false;
        }
        if (payload.vehicleCapacity() != null && payload.vehicleCapacity() <= 0) {
            return false;
        }
        BigDecimal ratio = payload.occupancyRatio();
        return ratio == null || (ratio.doubleValue() >= 0 && ratio.doubleValue() <= 3.0);
    }

    private static DataQualityIssueRaisedV1 issue(
            String issueCode, String severity, String entityType, String entityId, String field,
            String observedValue, String expectedRule, String message, Instant eventTime
    ) {
        return new DataQualityIssueRaisedV1(
                issueCode, severity, entityType, entityId, field, observedValue, expectedRule,
                message, eventTime, Instant.now(), null
        );
    }
}
