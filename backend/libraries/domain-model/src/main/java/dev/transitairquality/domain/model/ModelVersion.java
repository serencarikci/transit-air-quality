package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.ModelStatus;
import dev.transitairquality.domain.enums.PredictionType;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ModelVersion {

    private final UUID id;
    private final String modelId;
    private final String version;
    private final PredictionType predictionType;
    private final ModelStatus status;
    private final Instant trainedAt;
    private final Instant activatedAt;
    private final String artifactUri;
    private final Map<String, String> metrics;

    private ModelVersion(Builder builder) {
        Objects.requireNonNull(builder.modelId, "modelId");
        Objects.requireNonNull(builder.version, "version");
        Objects.requireNonNull(builder.predictionType, "predictionType");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.modelId = builder.modelId;
        this.version = builder.version;
        this.predictionType = builder.predictionType;
        this.status = builder.status != null ? builder.status : ModelStatus.TRAINING;
        this.trainedAt = builder.trainedAt;
        this.activatedAt = builder.activatedAt;
        this.artifactUri = builder.artifactUri;
        this.metrics = Collections.unmodifiableMap(new LinkedHashMap<>(builder.metrics));
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getModelId() {
        return modelId;
    }

    public String getVersion() {
        return version;
    }

    public PredictionType getPredictionType() {
        return predictionType;
    }

    public ModelStatus getStatus() {
        return status;
    }

    public Instant getTrainedAt() {
        return trainedAt;
    }

    public Instant getActivatedAt() {
        return activatedAt;
    }

    public String getArtifactUri() {
        return artifactUri;
    }

    public Map<String, String> getMetrics() {
        return metrics;
    }

    public static final class Builder {
        private UUID id;
        private String modelId;
        private String version;
        private PredictionType predictionType;
        private ModelStatus status;
        private Instant trainedAt;
        private Instant activatedAt;
        private String artifactUri;
        private final Map<String, String> metrics = new LinkedHashMap<>();

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder modelId(String modelId) {
            this.modelId = modelId;
            return this;
        }

        public Builder version(String version) {
            this.version = version;
            return this;
        }

        public Builder predictionType(PredictionType predictionType) {
            this.predictionType = predictionType;
            return this;
        }

        public Builder status(ModelStatus status) {
            this.status = status;
            return this;
        }

        public Builder trainedAt(Instant trainedAt) {
            this.trainedAt = trainedAt;
            return this;
        }

        public Builder activatedAt(Instant activatedAt) {
            this.activatedAt = activatedAt;
            return this;
        }

        public Builder artifactUri(String artifactUri) {
            this.artifactUri = artifactUri;
            return this;
        }

        public Builder putMetric(String key, String value) {
            metrics.put(key, value);
            return this;
        }

        public Builder metrics(Map<String, String> metrics) {
            this.metrics.clear();
            if (metrics != null) {
                this.metrics.putAll(metrics);
            }
            return this;
        }

        public ModelVersion build() {
            return new ModelVersion(this);
        }
    }
}
