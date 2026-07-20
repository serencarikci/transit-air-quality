package dev.transitairquality.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class SensorInstallation {

    private final UUID id;
    private final String sensorId;
    private final String vehicleId;
    private final Instant installedAt;
    private final Instant removedAt;
    private final String mountLocation;

    private SensorInstallation(Builder builder) {
        Objects.requireNonNull(builder.sensorId, "sensorId");
        Objects.requireNonNull(builder.vehicleId, "vehicleId");
        Objects.requireNonNull(builder.installedAt, "installedAt");
        if (builder.sensorId.trim().isEmpty()) {
            throw new IllegalArgumentException("sensorId must not be blank");
        }
        if (builder.vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("vehicleId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.sensorId = builder.sensorId.trim();
        this.vehicleId = builder.vehicleId.trim();
        this.installedAt = builder.installedAt;
        this.removedAt = builder.removedAt;
        this.mountLocation = builder.mountLocation;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getSensorId() {
        return sensorId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Instant getInstalledAt() {
        return installedAt;
    }

    public Instant getRemovedAt() {
        return removedAt;
    }

    public String getMountLocation() {
        return mountLocation;
    }

    public boolean isActive() {
        return removedAt == null;
    }

    public static final class Builder {
        private UUID id;
        private String sensorId;
        private String vehicleId;
        private Instant installedAt;
        private Instant removedAt;
        private String mountLocation;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder sensorId(String sensorId) {
            this.sensorId = sensorId;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder installedAt(Instant installedAt) {
            this.installedAt = installedAt;
            return this;
        }

        public Builder removedAt(Instant removedAt) {
            this.removedAt = removedAt;
            return this;
        }

        public Builder mountLocation(String mountLocation) {
            this.mountLocation = mountLocation;
            return this;
        }

        public SensorInstallation build() {
            return new SensorInstallation(this);
        }
    }
}
