package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;

public class PassengerObservationValidatedV1 {
  private final String vehicleId;
  private final String stopId;
  private final String tripId;
  private final Instant eventTime;
  private final Integer occupancyCount;
  private final BigDecimal occupancyRatio;
  private final String qualityStatus;

  public PassengerObservationValidatedV1(String vehicleId, String stopId, String tripId, Instant eventTime, Integer occupancyCount, BigDecimal occupancyRatio, String qualityStatus) {
    this.vehicleId = vehicleId;
    this.stopId = stopId;
    this.tripId = tripId;
    this.eventTime = eventTime;
    this.occupancyCount = occupancyCount;
    this.occupancyRatio = occupancyRatio;
    this.qualityStatus = qualityStatus;
  }

  public String getVehicleId() {
    return vehicleId;
  }

  public String vehicleId() {
    return vehicleId;
  }

  public String getStopId() {
    return stopId;
  }

  public String stopId() {
    return stopId;
  }

  public String getTripId() {
    return tripId;
  }

  public String tripId() {
    return tripId;
  }

  public Instant getEventTime() {
    return eventTime;
  }

  public Instant eventTime() {
    return eventTime;
  }

  public Integer getOccupancyCount() {
    return occupancyCount;
  }

  public Integer occupancyCount() {
    return occupancyCount;
  }

  public BigDecimal getOccupancyRatio() {
    return occupancyRatio;
  }

  public BigDecimal occupancyRatio() {
    return occupancyRatio;
  }

  public String getQualityStatus() {
    return qualityStatus;
  }

  public String qualityStatus() {
    return qualityStatus;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PassengerObservationValidatedV1 other = (PassengerObservationValidatedV1) o;
    return Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.stopId, other.stopId) &&
        Objects.equals(this.tripId, other.tripId) &&
        Objects.equals(this.eventTime, other.eventTime) &&
        Objects.equals(this.occupancyCount, other.occupancyCount) &&
        Objects.equals(this.occupancyRatio, other.occupancyRatio) &&
        Objects.equals(this.qualityStatus, other.qualityStatus);
  }

  @Override
  public int hashCode() {
    return Objects.hash(vehicleId, stopId, tripId, eventTime, occupancyCount, occupancyRatio, qualityStatus);
  }

  @Override
  public String toString() {
    return "PassengerObservationValidatedV1[vehicleId=" + vehicleId + ", stopId=" + stopId + ", tripId=" + tripId + ", eventTime=" + eventTime + ", occupancyCount=" + occupancyCount + ", occupancyRatio=" + occupancyRatio + ", qualityStatus=" + qualityStatus + "]";
  }
}
