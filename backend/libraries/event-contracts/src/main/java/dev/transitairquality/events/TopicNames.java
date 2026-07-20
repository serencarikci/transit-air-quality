package dev.transitairquality.events;

/**
 * Kafka topic names and partition-key guidance for TransitAirQuality.
 */
public final class TopicNames {

    public static final String TELEMETRY_RAW_V1 = "transit.telemetry.raw.v1";
    public static final String TELEMETRY_VALIDATED_V1 = "transit.telemetry.validated.v1";
    public static final String TELEMETRY_INVALID_V1 = "transit.telemetry.invalid.v1";
    public static final String TELEMETRY_LATE_V1 = "transit.telemetry.late.v1";
    public static final String PASSENGER_RAW_V1 = "transit.passenger.raw.v1";
    public static final String PASSENGER_VALIDATED_V1 = "transit.passenger.validated.v1";
    public static final String AIR_QUALITY_AGGREGATE_V1 = "transit.air-quality.aggregate.v1";
    public static final String OCCUPANCY_AGGREGATE_V1 = "transit.occupancy.aggregate.v1";
    public static final String DATA_QUALITY_ISSUE_V1 = "transit.data-quality.issue.v1";
    public static final String ALERT_CREATED_V1 = "transit.alert.created.v1";
    public static final String PREDICTION_REQUESTED_V1 = "transit.prediction.requested.v1";
    public static final String PREDICTION_COMPLETED_V1 = "transit.prediction.completed.v1";
    public static final String IMPORT_STATUS_V1 = "transit.import.status.v1";

    private TopicNames() {
    }
}
