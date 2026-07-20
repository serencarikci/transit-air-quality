package dev.transitairquality.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class Stop {

    private final UUID id;
    private final String stopId;
    private final String name;
    private final BigDecimal latitude;
    private final BigDecimal longitude;
    private final Instant createdAt;

    private Stop(Builder builder) {
        if (builder.stopId == null || builder.stopId.trim().isEmpty()) {
            throw new IllegalArgumentException("stopId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.stopId = builder.stopId.trim();
        this.name = builder.name;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.createdAt = builder.createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getStopId() {
        return stopId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static final class Builder {
        private UUID id;
        private String stopId;
        private String name;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private Instant createdAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder stopId(String stopId) {
            this.stopId = stopId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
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

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Stop build() {
            return new Stop(this);
        }
    }
}
