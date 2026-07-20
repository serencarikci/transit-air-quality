package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.AlertSeverity;
import dev.transitairquality.domain.enums.AlertType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Alert {

    private final UUID id;
    private final String alertId;
    private final AlertType alertType;
    private final AlertSeverity severity;
    private final String vehicleId;
    private final String sensorId;
    private final String title;
    private final String message;
    private final Instant raisedAt;
    private final Instant acknowledgedAt;
    private final String acknowledgedBy;
    private final Instant resolvedAt;
    private final String resolvedBy;

    private Alert(Builder builder) {
        Objects.requireNonNull(builder.alertType, "alertType");
        Objects.requireNonNull(builder.severity, "severity");
        Objects.requireNonNull(builder.title, "title");
        Objects.requireNonNull(builder.message, "message");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.alertId = builder.alertId != null ? builder.alertId : this.id.toString();
        this.alertType = builder.alertType;
        this.severity = builder.severity;
        this.vehicleId = builder.vehicleId;
        this.sensorId = builder.sensorId;
        this.title = builder.title;
        this.message = builder.message;
        this.raisedAt = builder.raisedAt != null ? builder.raisedAt : Instant.now();
        this.acknowledgedAt = builder.acknowledgedAt;
        this.acknowledgedBy = builder.acknowledgedBy;
        this.resolvedAt = builder.resolvedAt;
        this.resolvedBy = builder.resolvedBy;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Alert acknowledge(Instant at, String actor) {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(actor, "actor");
        if (acknowledgedAt != null) {
            return this;
        }
        return toBuilder().acknowledgedAt(at).acknowledgedBy(actor).build();
    }

    public Alert resolve(Instant at, String actor) {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(actor, "actor");
        if (resolvedAt != null) {
            return this;
        }
        return toBuilder().resolvedAt(at).resolvedBy(actor).build();
    }

    private Builder toBuilder() {
        return builder()
                .id(id)
                .alertId(alertId)
                .alertType(alertType)
                .severity(severity)
                .vehicleId(vehicleId)
                .sensorId(sensorId)
                .title(title)
                .message(message)
                .raisedAt(raisedAt)
                .acknowledgedAt(acknowledgedAt)
                .acknowledgedBy(acknowledgedBy)
                .resolvedAt(resolvedAt)
                .resolvedBy(resolvedBy);
    }

    public UUID getId() {
        return id;
    }

    public String getAlertId() {
        return alertId;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getSensorId() {
        return sensorId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Instant getRaisedAt() {
        return raisedAt;
    }

    public Instant getAcknowledgedAt() {
        return acknowledgedAt;
    }

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public static final class Builder {
        private UUID id;
        private String alertId;
        private AlertType alertType;
        private AlertSeverity severity;
        private String vehicleId;
        private String sensorId;
        private String title;
        private String message;
        private Instant raisedAt;
        private Instant acknowledgedAt;
        private String acknowledgedBy;
        private Instant resolvedAt;
        private String resolvedBy;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder alertId(String alertId) {
            this.alertId = alertId;
            return this;
        }

        public Builder alertType(AlertType alertType) {
            this.alertType = alertType;
            return this;
        }

        public Builder severity(AlertSeverity severity) {
            this.severity = severity;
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

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder raisedAt(Instant raisedAt) {
            this.raisedAt = raisedAt;
            return this;
        }

        public Builder acknowledgedAt(Instant acknowledgedAt) {
            this.acknowledgedAt = acknowledgedAt;
            return this;
        }

        public Builder acknowledgedBy(String acknowledgedBy) {
            this.acknowledgedBy = acknowledgedBy;
            return this;
        }

        public Builder resolvedAt(Instant resolvedAt) {
            this.resolvedAt = resolvedAt;
            return this;
        }

        public Builder resolvedBy(String resolvedBy) {
            this.resolvedBy = resolvedBy;
            return this;
        }

        public Alert build() {
            return new Alert(this);
        }
    }
}
