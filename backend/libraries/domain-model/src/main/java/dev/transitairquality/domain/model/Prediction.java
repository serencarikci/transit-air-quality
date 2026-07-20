package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.PredictionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class Prediction {

    private final UUID id;
    private final String predictionId;
    private final PredictionType predictionType;
    private final String modelId;
    private final String vehicleId;
    private final BigDecimal predictedValue;
    private final String predictedLabel;
    private final Instant requestedAt;
    private final Instant completedAt;
    private final Map<String, Object> features;

    private Prediction(Builder builder) {
        Objects.requireNonNull(builder.predictionType, "predictionType");
        Objects.requireNonNull(builder.vehicleId, "vehicleId");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.predictionId = builder.predictionId != null ? builder.predictionId : this.id.toString();
        this.predictionType = builder.predictionType;
        this.modelId = builder.modelId;
        this.vehicleId = builder.vehicleId;
        this.predictedValue = builder.predictedValue;
        this.predictedLabel = builder.predictedLabel;
        this.requestedAt = builder.requestedAt;
        this.completedAt = builder.completedAt;
        this.features = Collections.unmodifiableMap(new LinkedHashMap<>(builder.features));
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getPredictionId() {
        return predictionId;
    }

    public PredictionType getPredictionType() {
        return predictionType;
    }

    public String getModelId() {
        return modelId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public BigDecimal getPredictedValue() {
        return predictedValue;
    }

    public String getPredictedLabel() {
        return predictedLabel;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Map<String, Object> getFeatures() {
        return features;
    }

    public static final class Builder {
        private UUID id;
        private String predictionId;
        private PredictionType predictionType;
        private String modelId;
        private String vehicleId;
        private BigDecimal predictedValue;
        private String predictedLabel;
        private Instant requestedAt;
        private Instant completedAt;
        private final Map<String, Object> features = new LinkedHashMap<>();

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder predictionId(String predictionId) {
            this.predictionId = predictionId;
            return this;
        }

        public Builder predictionType(PredictionType predictionType) {
            this.predictionType = predictionType;
            return this;
        }

        public Builder modelId(String modelId) {
            this.modelId = modelId;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder predictedValue(BigDecimal predictedValue) {
            this.predictedValue = predictedValue;
            return this;
        }

        public Builder predictedLabel(String predictedLabel) {
            this.predictedLabel = predictedLabel;
            return this;
        }

        public Builder requestedAt(Instant requestedAt) {
            this.requestedAt = requestedAt;
            return this;
        }

        public Builder completedAt(Instant completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public Builder putFeature(String key, Object value) {
            features.put(key, value);
            return this;
        }

        public Builder features(Map<String, Object> features) {
            this.features.clear();
            if (features != null) {
                this.features.putAll(features);
            }
            return this;
        }

        public Prediction build() {
            return new Prediction(this);
        }
    }
}
