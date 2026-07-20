package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.AlertSeverity;
import dev.transitairquality.domain.enums.QualityStatus;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class DataQualityIssue {

    private final UUID id;
    private final String issueCode;
    private final AlertSeverity severity;
    private final String entityType;
    private final String entityId;
    private final String field;
    private final String observedValue;
    private final String expectedRule;
    private final String message;
    private final Instant eventTime;
    private final Instant detectedAt;
    private final String sourceFile;
    private final QualityStatus qualityStatus;

    private DataQualityIssue(Builder builder) {
        Objects.requireNonNull(builder.issueCode, "issueCode");
        Objects.requireNonNull(builder.entityType, "entityType");
        Objects.requireNonNull(builder.entityId, "entityId");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.issueCode = builder.issueCode;
        this.severity = builder.severity != null ? builder.severity : AlertSeverity.WARNING;
        this.entityType = builder.entityType;
        this.entityId = builder.entityId;
        this.field = builder.field;
        this.observedValue = builder.observedValue;
        this.expectedRule = builder.expectedRule;
        this.message = builder.message;
        this.eventTime = builder.eventTime;
        this.detectedAt = builder.detectedAt != null ? builder.detectedAt : Instant.now();
        this.sourceFile = builder.sourceFile;
        this.qualityStatus = builder.qualityStatus != null ? builder.qualityStatus : QualityStatus.INVALID;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getIssueCode() {
        return issueCode;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getField() {
        return field;
    }

    public String getObservedValue() {
        return observedValue;
    }

    public String getExpectedRule() {
        return expectedRule;
    }

    public String getMessage() {
        return message;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public QualityStatus getQualityStatus() {
        return qualityStatus;
    }

    public static final class Builder {
        private UUID id;
        private String issueCode;
        private AlertSeverity severity;
        private String entityType;
        private String entityId;
        private String field;
        private String observedValue;
        private String expectedRule;
        private String message;
        private Instant eventTime;
        private Instant detectedAt;
        private String sourceFile;
        private QualityStatus qualityStatus;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder issueCode(String issueCode) {
            this.issueCode = issueCode;
            return this;
        }

        public Builder severity(AlertSeverity severity) {
            this.severity = severity;
            return this;
        }

        public Builder entityType(String entityType) {
            this.entityType = entityType;
            return this;
        }

        public Builder entityId(String entityId) {
            this.entityId = entityId;
            return this;
        }

        public Builder field(String field) {
            this.field = field;
            return this;
        }

        public Builder observedValue(String observedValue) {
            this.observedValue = observedValue;
            return this;
        }

        public Builder expectedRule(String expectedRule) {
            this.expectedRule = expectedRule;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder eventTime(Instant eventTime) {
            this.eventTime = eventTime;
            return this;
        }

        public Builder detectedAt(Instant detectedAt) {
            this.detectedAt = detectedAt;
            return this;
        }

        public Builder sourceFile(String sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        public Builder qualityStatus(QualityStatus qualityStatus) {
            this.qualityStatus = qualityStatus;
            return this;
        }

        public DataQualityIssue build() {
            return new DataQualityIssue(this);
        }
    }
}
