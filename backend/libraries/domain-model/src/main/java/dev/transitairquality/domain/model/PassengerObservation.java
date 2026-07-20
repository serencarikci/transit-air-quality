package dev.transitairquality.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class PassengerObservation {

    private static final int RATIO_SCALE = 4;

    private final UUID id;
    private final String vehicleId;
    private final String stopId;
    private final String tripId;
    private final Instant eventTime;
    private final Integer passengerRideCount;
    private final Integer boardingCount;
    private final Integer alightingCount;
    private final Integer vehicleCapacity;
    private final Integer occupancyCount;
    private final BigDecimal occupancyRatio;
    private final BigDecimal multiplier;
    private final String sourceFile;

    private PassengerObservation(Builder builder) {
        Objects.requireNonNull(builder.vehicleId, "vehicleId");
        Objects.requireNonNull(builder.eventTime, "eventTime");

        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.vehicleId = builder.vehicleId;
        this.stopId = builder.stopId;
        this.tripId = builder.tripId;
        this.eventTime = builder.eventTime;
        this.passengerRideCount = builder.passengerRideCount;
        this.boardingCount = builder.boardingCount;
        this.alightingCount = builder.alightingCount;
        this.vehicleCapacity = builder.vehicleCapacity;
        this.occupancyCount = builder.occupancyCount;
        this.multiplier = builder.multiplier;
        this.sourceFile = builder.sourceFile;
        this.occupancyRatio = builder.occupancyRatio != null
                ? builder.occupancyRatio
                : computeOccupancyRatio(builder.occupancyCount, builder.vehicleCapacity);
    }

    public static BigDecimal computeOccupancyRatio(Integer occupancyCount, Integer vehicleCapacity) {
        if (occupancyCount == null || vehicleCapacity == null || vehicleCapacity <= 0) {
            return null;
        }
        return BigDecimal.valueOf(occupancyCount)
                .divide(BigDecimal.valueOf(vehicleCapacity), RATIO_SCALE, RoundingMode.HALF_UP);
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

    public String getStopId() {
        return stopId;
    }

    public String getTripId() {
        return tripId;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public Integer getPassengerRideCount() {
        return passengerRideCount;
    }

    public Integer getBoardingCount() {
        return boardingCount;
    }

    public Integer getAlightingCount() {
        return alightingCount;
    }

    public Integer getVehicleCapacity() {
        return vehicleCapacity;
    }

    public Integer getOccupancyCount() {
        return occupancyCount;
    }

    public BigDecimal getOccupancyRatio() {
        return occupancyRatio;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public static final class Builder {
        private UUID id;
        private String vehicleId;
        private String stopId;
        private String tripId;
        private Instant eventTime;
        private Integer passengerRideCount;
        private Integer boardingCount;
        private Integer alightingCount;
        private Integer vehicleCapacity;
        private Integer occupancyCount;
        private BigDecimal occupancyRatio;
        private BigDecimal multiplier;
        private String sourceFile;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder vehicleId(String vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public Builder stopId(String stopId) {
            this.stopId = stopId;
            return this;
        }

        public Builder tripId(String tripId) {
            this.tripId = tripId;
            return this;
        }

        public Builder eventTime(Instant eventTime) {
            this.eventTime = eventTime;
            return this;
        }

        public Builder passengerRideCount(Integer passengerRideCount) {
            this.passengerRideCount = passengerRideCount;
            return this;
        }

        public Builder boardingCount(Integer boardingCount) {
            this.boardingCount = boardingCount;
            return this;
        }

        public Builder alightingCount(Integer alightingCount) {
            this.alightingCount = alightingCount;
            return this;
        }

        public Builder vehicleCapacity(Integer vehicleCapacity) {
            this.vehicleCapacity = vehicleCapacity;
            return this;
        }

        public Builder occupancyCount(Integer occupancyCount) {
            this.occupancyCount = occupancyCount;
            return this;
        }

        public Builder occupancyRatio(BigDecimal occupancyRatio) {
            this.occupancyRatio = occupancyRatio;
            return this;
        }

        public Builder multiplier(BigDecimal multiplier) {
            this.multiplier = multiplier;
            return this;
        }

        public Builder sourceFile(String sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        public PassengerObservation build() {
            return new PassengerObservation(this);
        }
    }
}
