package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;

public class OccupancyAggregateV1 {
  private final String vehicleId;
  private final Instant windowStart;
  private final Instant windowEnd;
  private final BigDecimal avgOccupancyRatio;
  private final Integer maxOccupancyCount;
  private final long observationCount;
  private final boolean alertTriggered;

  public OccupancyAggregateV1(String vehicleId, Instant windowStart, Instant windowEnd, BigDecimal avgOccupancyRatio, Integer maxOccupancyCount, long observationCount, boolean alertTriggered) {
    this.vehicleId = vehicleId;
    this.windowStart = windowStart;
    this.windowEnd = windowEnd;
    this.avgOccupancyRatio = avgOccupancyRatio;
    this.maxOccupancyCount = maxOccupancyCount;
    this.observationCount = observationCount;
    this.alertTriggered = alertTriggered;
  }

  public String getVehicleId() {
    return vehicleId;
  }

  public String vehicleId() {
    return vehicleId;
  }

  public Instant getWindowStart() {
    return windowStart;
  }

  public Instant windowStart() {
    return windowStart;
  }

  public Instant getWindowEnd() {
    return windowEnd;
  }

  public Instant windowEnd() {
    return windowEnd;
  }

  public BigDecimal getAvgOccupancyRatio() {
    return avgOccupancyRatio;
  }

  public BigDecimal avgOccupancyRatio() {
    return avgOccupancyRatio;
  }

  public Integer getMaxOccupancyCount() {
    return maxOccupancyCount;
  }

  public Integer maxOccupancyCount() {
    return maxOccupancyCount;
  }

  public long getObservationCount() {
    return observationCount;
  }

  public long observationCount() {
    return observationCount;
  }

  public boolean isAlertTriggered() {
    return alertTriggered;
  }

  public boolean alertTriggered() {
    return alertTriggered;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    OccupancyAggregateV1 other = (OccupancyAggregateV1) o;
    return Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.windowStart, other.windowStart) &&
        Objects.equals(this.windowEnd, other.windowEnd) &&
        Objects.equals(this.avgOccupancyRatio, other.avgOccupancyRatio) &&
        Objects.equals(this.maxOccupancyCount, other.maxOccupancyCount) &&
        Objects.equals(this.observationCount, other.observationCount) &&
        Objects.equals(this.alertTriggered, other.alertTriggered);
  }

  @Override
  public int hashCode() {
    return Objects.hash(vehicleId, windowStart, windowEnd, avgOccupancyRatio, maxOccupancyCount, observationCount, alertTriggered);
  }

  @Override
  public String toString() {
    return "OccupancyAggregateV1[vehicleId=" + vehicleId + ", windowStart=" + windowStart + ", windowEnd=" + windowEnd + ", avgOccupancyRatio=" + avgOccupancyRatio + ", maxOccupancyCount=" + maxOccupancyCount + ", observationCount=" + observationCount + ", alertTriggered=" + alertTriggered + "]";
  }
}
