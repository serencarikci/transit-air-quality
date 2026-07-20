package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.MeasurementUnit;
import dev.transitairquality.domain.enums.MetricType;
import dev.transitairquality.domain.enums.QualityStatus;
import dev.transitairquality.domain.enums.SensorModel;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class SensorMeasurement {

    private final UUID id;
    private final String eventId;
    private final String vehicleId;
    private final String sensorId;
    private final SensorModel sensorModel;
    private final MetricType metric;
    private final BigDecimal numericValue;
    private final MeasurementUnit unit;
    private final Instant eventTime;
    private final Instant ingestedAt;
    private final BigDecimal latitude;
    private final BigDecimal longitude;
    private final QualityStatus qualityStatus;
    private final String sourceFile;
    private final Map<String, String> metadata;

    private SensorMeasurement(Builder builder) {
        if (builder.sensorId == null || builder.sensorId.trim().isEmpty()) {
            throw new IllegalArgumentException("sensorId must not be blank");
        }
        Objects.requireNonNull(builder.eventId, "eventId");
        Objects.requireNonNull(builder.vehicleId, "vehicleId");
        Objects.requireNonNull(builder.sensorModel, "sensorModel");
        Objects.requireNonNull(builder.metric, "metric");
        Objects.requireNonNull(builder.numericValue, "numericValue");
        Objects.requireNonNull(builder.unit, "unit");
        Objects.requireNonNull(builder.eventTime, "eventTime");

        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.eventId = builder.eventId;
        this.vehicleId = builder.vehicleId;
        this.sensorId = builder.sensorId.trim();
        this.sensorModel = builder.sensorModel;
        this.metric = builder.metric;
        this.numericValue = builder.numericValue;
        this.unit = builder.unit;
        this.eventTime = builder.eventTime;
        this.ingestedAt = builder.ingestedAt;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.qualityStatus = builder.qualityStatus != null ? builder.qualityStatus : QualityStatus.VALID;
        this.sourceFile = builder.sourceFile;
        this.metadata = Collections.unmodifiableMap(new LinkedHashMap<>(builder.metadata));
    }

    public static Builder builder() {
        return new Builder();
    }

    public SensorMeasurement withQualityStatus(QualityStatus newStatus) {
        Objects.requireNonNull(newStatus, "qualityStatus");
        return builder()
                .id(id)
                .eventId(eventId)
                .vehicleId(vehicleId)
                .sensorId(sensorId)
                .sensorModel(sensorModel)
                .metric(metric)
                .numericValue(numericValue)
                .unit(unit)
                .eventTime(eventTime)
                .ingestedAt(ingestedAt)
                .latitude(latitude)
                .longitude(longitude)
                .qualityStatus(newStatus)
                .sourceFile(sourceFile)
                .metadata(metadata)
                .build();
    }

    public UUID getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getSensorId() {
        return sensorId;
    }

    public SensorModel getSensorModel() {
        return sensorModel;
    }

    public MetricType getMetric() {
        return metric;
    }

    public BigDecimal getNumericValue() {
        return numericValue;
    }

    public MeasurementUnit getUnit() {
        return unit;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public Instant getIngestedAt() {
        return ingestedAt;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public QualityStatus getQualityStatus() {
        return qualityStatus;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public static final class Builder {
        private UUID id;
        private String eventId;
        private String vehicleId;
        private String sensorId;
        private SensorModel sensorModel;
        private MetricType metric;
        private BigDecimal numericValue;
        private MeasurementUnit unit;
        private Instant eventTime;
        private Instant ingestedAt;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private QualityStatus qualityStatus;
        private String sourceFile;
        private final Map<String, String> metadata = new LinkedHashMap<>();

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder sensorId(String sensorId) {
            this.sensorId = sensorId;
            return this;
        }

        public Builder sensorModel(SensorModel sensorModel) {
            this.sensorModel = sensorModel;
            return this;
        }

        public Builder metric(MetricType metric) {
            this.metric = metric;
            return this;
        }

        public Builder numericValue(BigDecimal numericValue) {
            this.numericValue = numericValue;
            return this;
        }

        public Builder unit(MeasurementUnit unit) {
            this.unit = unit;
            return this;
        }

        public Builder eventTime(Instant eventTime) {
            this.eventTime = eventTime;
            return this;
        }

        public Builder ingestedAt(Instant ingestedAt) {
            this.ingestedAt = ingestedAt;
            return this;
        }

        public Builder latitude(BigDecimal latitude) {
            this.latitude = latitude;
            return this;
        }

        public Builder longitude(BigDecimal longitude) {
            this.longitude = longitude;
            return this;
        }

        public Builder qualityStatus(QualityStatus qualityStatus) {
            this.qualityStatus = qualityStatus;
            return this;
        }

        public Builder sourceFile(String sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        public Builder putMetadata(String key, String value) {
            metadata.put(key, value);
            return this;
        }

        public Builder metadata(Map<String, String> metadata) {
            this.metadata.clear();
            if (metadata != null) {
                this.metadata.putAll(metadata);
            }
            return this;
        }

        public SensorMeasurement build() {
            return new SensorMeasurement(this);
        }
    }
}
