package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;

public class AirQualityAggregateV1 {
  private final String vehicleId;
  private final Instant windowStart;
  private final Instant windowEnd;
  private final String metric;
  private final BigDecimal min;
  private final BigDecimal max;
  private final BigDecimal avg;
  private final BigDecimal stddev;
  private final long count;
  private final BigDecimal airQualityRiskScore;
  private final String riskLevel;

  public AirQualityAggregateV1(String vehicleId, Instant windowStart, Instant windowEnd, String metric, BigDecimal min, BigDecimal max, BigDecimal avg, BigDecimal stddev, long count, BigDecimal airQualityRiskScore, String riskLevel) {
    this.vehicleId = vehicleId;
    this.windowStart = windowStart;
    this.windowEnd = windowEnd;
    this.metric = metric;
    this.min = min;
    this.max = max;
    this.avg = avg;
    this.stddev = stddev;
    this.count = count;
    this.airQualityRiskScore = airQualityRiskScore;
    this.riskLevel = riskLevel;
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

  public String getMetric() {
    return metric;
  }

  public String metric() {
    return metric;
  }

  public BigDecimal getMin() {
    return min;
  }

  public BigDecimal min() {
    return min;
  }

  public BigDecimal getMax() {
    return max;
  }

  public BigDecimal max() {
    return max;
  }

  public BigDecimal getAvg() {
    return avg;
  }

  public BigDecimal avg() {
    return avg;
  }

  public BigDecimal getStddev() {
    return stddev;
  }

  public BigDecimal stddev() {
    return stddev;
  }

  public long getCount() {
    return count;
  }

  public long count() {
    return count;
  }

  public BigDecimal getAirQualityRiskScore() {
    return airQualityRiskScore;
  }

  public BigDecimal airQualityRiskScore() {
    return airQualityRiskScore;
  }

  public String getRiskLevel() {
    return riskLevel;
  }

  public String riskLevel() {
    return riskLevel;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    AirQualityAggregateV1 other = (AirQualityAggregateV1) o;
    return Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.windowStart, other.windowStart) &&
        Objects.equals(this.windowEnd, other.windowEnd) &&
        Objects.equals(this.metric, other.metric) &&
        Objects.equals(this.min, other.min) &&
        Objects.equals(this.max, other.max) &&
        Objects.equals(this.avg, other.avg) &&
        Objects.equals(this.stddev, other.stddev) &&
        Objects.equals(this.count, other.count) &&
        Objects.equals(this.airQualityRiskScore, other.airQualityRiskScore) &&
        Objects.equals(this.riskLevel, other.riskLevel);
  }

  @Override
  public int hashCode() {
    return Objects.hash(vehicleId, windowStart, windowEnd, metric, min, max, avg, stddev, count, airQualityRiskScore, riskLevel);
  }

  @Override
  public String toString() {
    return "AirQualityAggregateV1[vehicleId=" + vehicleId + ", windowStart=" + windowStart + ", windowEnd=" + windowEnd + ", metric=" + metric + ", min=" + min + ", max=" + max + ", avg=" + avg + ", stddev=" + stddev + ", count=" + count + ", airQualityRiskScore=" + airQualityRiskScore + ", riskLevel=" + riskLevel + "]";
  }
}
