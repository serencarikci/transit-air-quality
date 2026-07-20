package dev.transitairquality.stream.function;

import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.events.payload.v1.DataQualityIssueRaisedV1;
import dev.transitairquality.events.payload.v1.SensorMeasurementReceivedV1;
import dev.transitairquality.stream.model.Measurement;
import dev.transitairquality.stream.serde.EnvelopeCodec;
import org.apache.flink.streaming.api.functions.ProcessFunction;
import org.apache.flink.util.Collector;
import org.apache.flink.util.OutputTag;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Parses raw JSON Kafka records ({@code EventEnvelope<SensorMeasurementReceivedV1>}) and
 * validates the payload schema.
 *
 * <p>Valid records (all required fields present, numeric value present) flow to the main
 * output as {@link Measurement} with {@code qualityStatus} set to {@code VALID} or
 * {@code SUSPECT} (out-of-plausible-range values are flagged but not dropped). Malformed JSON
 * or missing required fields are routed to the {@link #INVALID_TAG} side output as
 * {@link DataQualityIssueRaisedV1}, destined for the dead-letter and data-quality topics.
 */
public class ValidateMeasurementFunction extends ProcessFunction<String, Measurement> {

    public static final OutputTag<DataQualityIssueRaisedV1> INVALID_TAG =
            new OutputTag<>("invalid-telemetry") {};

    /** Coarse plausibility bounds per metric, used only to flag SUSPECT values (never dropped). */
    private static final Map<String, double[]> PLAUSIBLE_RANGES = plausibleRanges();

    private static Map<String, double[]> plausibleRanges() {
        Map<String, double[]> map = new HashMap<>();
        map.put("CO2", new double[]{0, 10_000});
        map.put("PM25", new double[]{0, 1_000});
        map.put("PM10", new double[]{0, 1_000});
        map.put("CO", new double[]{0, 1_000});
        map.put("SO2", new double[]{0, 1_000});
        map.put("O3", new double[]{0, 1_000});
        map.put("TEMPERATURE", new double[]{-40, 60});
        map.put("HUMIDITY", new double[]{0, 100});
        map.put("PRESSURE", new double[]{800, 1_100});
        map.put("VOC", new double[]{0, 5_000});
        map.put("IAQ", new double[]{0, 500});
        return Map.copyOf(map);
    }

    private final EnvelopeCodec codec = new EnvelopeCodec();

    @Override
    public void processElement(String raw, ProcessFunction<String, Measurement>.Context ctx, Collector<Measurement> out) {
        EventEnvelope<SensorMeasurementReceivedV1> envelope;
        try {
            envelope = codec.decode(raw, SensorMeasurementReceivedV1.class);
        } catch (Exception e) {
            ctx.output(INVALID_TAG, issue(
                    "MALFORMED_JSON", "CRITICAL", "SensorMeasurement", null, null, raw,
                    "must be a valid EventEnvelope<SensorMeasurementReceivedV1> JSON document",
                    "Failed to parse raw telemetry payload: " + e.getMessage(), null
            ));
            return;
        }

        SensorMeasurementReceivedV1 payload = envelope.payload();
        String missingField = firstMissingField(payload);
        if (missingField != null) {
            ctx.output(INVALID_TAG, issue(
                    "MISSING_REQUIRED_FIELD", "HIGH", "SensorMeasurement",
                    payload.sensorId(), missingField, String.valueOf(fieldValue(payload, missingField)),
                    missingField + " must not be null/blank",
                    "Rejected telemetry event " + envelope.eventId() + ": missing " + missingField,
                    payload.eventTime()
            ));
            return;
        }

        String qualityStatus = isPlausible(payload.metric(), payload.numericValue()) ? "VALID" : "SUSPECT";

        Map<String, Object> metadata = payload.metadata() != null ? new HashMap<>(payload.metadata()) : new HashMap<>();

        out.collect(new Measurement(
                payload.eventId(),
                payload.vehicleId(),
                payload.sensorId(),
                payload.sensorModel(),
                payload.metric() != null ? payload.metric().toUpperCase(java.util.Locale.ROOT) : null,
                payload.numericValue(),
                payload.unit(),
                null,
                null,
                payload.eventTime(),
                payload.ingestedAt() != null ? payload.ingestedAt() : Instant.now(),
                payload.latitude(),
                payload.longitude(),
                qualityStatus,
                payload.sourceFile(),
                metadata
        ));
    }

    private static String firstMissingField(SensorMeasurementReceivedV1 payload) {
        if (isBlank(payload.eventId())) {
            return "eventId";
        }
        if (isBlank(payload.vehicleId())) {
            return "vehicleId";
        }
        if (isBlank(payload.sensorId())) {
            return "sensorId";
        }
        if (isBlank(payload.metric())) {
            return "metric";
        }
        if (payload.numericValue() == null) {
            return "numericValue";
        }
        if (isBlank(payload.unit())) {
            return "unit";
        }
        if (payload.eventTime() == null) {
            return "eventTime";
        }
        return null;
    }

    private static Object fieldValue(SensorMeasurementReceivedV1 payload, String field) {
        return switch (field) {
            case "eventId" -> payload.eventId();
            case "vehicleId" -> payload.vehicleId();
            case "sensorId" -> payload.sensorId();
            case "metric" -> payload.metric();
            case "numericValue" -> payload.numericValue();
            case "unit" -> payload.unit();
            case "eventTime" -> payload.eventTime();
            default -> null;
        };
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean isPlausible(String metric, BigDecimal value) {
        if (metric == null || value == null) {
            return false;
        }
        double[] range = PLAUSIBLE_RANGES.get(metric.toUpperCase(java.util.Locale.ROOT));
        if (range == null) {
            return true;
        }
        double v = value.doubleValue();
        return v >= range[0] && v <= range[1];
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
