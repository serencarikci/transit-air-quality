package dev.transitairquality.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Trip {

    private final UUID id;
    private final String tripId;
    private final String routeId;
    private final String vehicleId;
    private final Instant scheduledStart;
    private final Instant scheduledEnd;
    private final Instant actualStart;
    private final Instant actualEnd;

    private Trip(Builder builder) {
        Objects.requireNonNull(builder.tripId, "tripId");
        if (builder.tripId.trim().isEmpty()) {
            throw new IllegalArgumentException("tripId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.tripId = builder.tripId.trim();
        this.routeId = builder.routeId;
        this.vehicleId = builder.vehicleId;
        this.scheduledStart = builder.scheduledStart;
        this.scheduledEnd = builder.scheduledEnd;
        this.actualStart = builder.actualStart;
        this.actualEnd = builder.actualEnd;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getTripId() {
        return tripId;
    }

    public String getRouteId() {
        return routeId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Instant getScheduledStart() {
        return scheduledStart;
    }

    public Instant getScheduledEnd() {
        return scheduledEnd;
    }

    public Instant getActualStart() {
        return actualStart;
    }

    public Instant getActualEnd() {
        return actualEnd;
    }

    public static final class Builder {
        private UUID id;
        private String tripId;
        private String routeId;
        private String vehicleId;
        private Instant scheduledStart;
        private Instant scheduledEnd;
        private Instant actualStart;
        private Instant actualEnd;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder tripId(String tripId) {
            this.tripId = tripId;
            return this;
        }

        public Builder routeId(String routeId) {
            this.routeId = routeId;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder scheduledStart(Instant scheduledStart) {
            this.scheduledStart = scheduledStart;
            return this;
        }

        public Builder scheduledEnd(Instant scheduledEnd) {
            this.scheduledEnd = scheduledEnd;
            return this;
        }

        public Builder actualStart(Instant actualStart) {
            this.actualStart = actualStart;
            return this;
        }

        public Builder actualEnd(Instant actualEnd) {
            this.actualEnd = actualEnd;
            return this;
        }

        public Trip build() {
            return new Trip(this);
        }
    }
}
