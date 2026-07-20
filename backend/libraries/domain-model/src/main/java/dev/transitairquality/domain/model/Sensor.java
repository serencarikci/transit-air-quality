package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.SensorModel;

import java.time.Instant;
import java.util.UUID;

public final class Sensor {

    private final UUID id;
    private final String sensorId;
    private final SensorModel model;
    private final String serialNumber;
    private final String firmwareVersion;
    private final Instant registeredAt;

    private Sensor(Builder builder) {
        if (builder.sensorId == null || builder.sensorId.trim().isEmpty()) {
            throw new IllegalArgumentException("sensorId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.sensorId = builder.sensorId.trim();
        this.model = builder.model != null ? builder.model : SensorModel.UNKNOWN;
        this.serialNumber = builder.serialNumber;
        this.firmwareVersion = builder.firmwareVersion;
        this.registeredAt = builder.registeredAt;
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

    public SensorModel getModel() {
        return model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getFirmwareVersion() {
        return firmwareVersion;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public static final class Builder {
        private UUID id;
        private String sensorId;
        private SensorModel model;
        private String serialNumber;
        private String firmwareVersion;
        private Instant registeredAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder sensorId(String sensorId) {
            this.sensorId = sensorId;
            return this;
        }

        public Builder model(SensorModel model) {
            this.model = model;
            return this;
        }

        public Builder serialNumber(String serialNumber) {
            this.serialNumber = serialNumber;
            return this;
        }

        public Builder firmwareVersion(String firmwareVersion) {
            this.firmwareVersion = firmwareVersion;
            return this;
        }

        public Builder registeredAt(Instant registeredAt) {
            this.registeredAt = registeredAt;
            return this;
        }

        public Sensor build() {
            return new Sensor(this);
        }
    }
}
