package dev.transitairquality.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Vehicle {

    private final UUID id;
    private final String vehicleId;
    private final String fleetCode;
    private final int passengerCapacity;
    private final boolean active;
    private final Instant registeredAt;

    private Vehicle(Builder builder) {
        if (builder.vehicleId == null || builder.vehicleId.isBlank()) {
            throw new IllegalArgumentException("vehicleId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.vehicleId = builder.vehicleId.trim();
        this.fleetCode = builder.fleetCode;
        this.passengerCapacity = builder.passengerCapacity;
        this.active = builder.active;
        this.registeredAt = builder.registeredAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getFleetCode() {
        return fleetCode;
    }

    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public static final class Builder {
        private UUID id;
        private String vehicleId;
        private String fleetCode;
        private int passengerCapacity;
        private boolean active = true;
        private Instant registeredAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder fleetCode(String fleetCode) {
            this.fleetCode = fleetCode;
            return this;
        }

        public Builder passengerCapacity(int passengerCapacity) {
            this.passengerCapacity = passengerCapacity;
            return this;
        }

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public Builder registeredAt(Instant registeredAt) {
            this.registeredAt = registeredAt;
            return this;
        }

        public Vehicle build() {
            return new Vehicle(this);
        }
    }
}
