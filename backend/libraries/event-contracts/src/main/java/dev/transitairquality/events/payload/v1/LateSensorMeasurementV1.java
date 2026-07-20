package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;

public class LateSensorMeasurementV1 {
  private final String eventId;
  private final String vehicleId;
  private final String sensorId;
  private final String metric;
  private final Instant eventTime;
  private final Instant watermark;
  private final BigDecimal numericValue;

  public LateSensorMeasurementV1(String eventId, String vehicleId, String sensorId, String metric, Instant eventTime, Instant watermark, BigDecimal numericValue) {
    this.eventId = eventId;
    this.vehicleId = vehicleId;
    this.sensorId = sensorId;
    this.metric = metric;
    this.eventTime = eventTime;
    this.watermark = watermark;
    this.numericValue = numericValue;
  }

  public String getEventId() {
    return eventId;
  }

  public String eventId() {
    return eventId;
  }

  public String getVehicleId() {
    return vehicleId;
  }

  public String vehicleId() {
    return vehicleId;
  }

  public String getSensorId() {
    return sensorId;
  }

  public String sensorId() {
    return sensorId;
  }

  public String getMetric() {
    return metric;
  }

  public String metric() {
    return metric;
  }

  public Instant getEventTime() {
    return eventTime;
  }

  public Instant eventTime() {
    return eventTime;
  }

  public Instant getWatermark() {
    return watermark;
  }

  public Instant watermark() {
    return watermark;
  }

  public BigDecimal getNumericValue() {
    return numericValue;
  }

  public BigDecimal numericValue() {
    return numericValue;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    LateSensorMeasurementV1 other = (LateSensorMeasurementV1) o;
    return Objects.equals(this.eventId, other.eventId) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.sensorId, other.sensorId) &&
        Objects.equals(this.metric, other.metric) &&
        Objects.equals(this.eventTime, other.eventTime) &&
        Objects.equals(this.watermark, other.watermark) &&
        Objects.equals(this.numericValue, other.numericValue);
  }

  @Override
  public int hashCode() {
    return Objects.hash(eventId, vehicleId, sensorId, metric, eventTime, watermark, numericValue);
  }

  @Override
  public String toString() {
    return "LateSensorMeasurementV1[eventId=" + eventId + ", vehicleId=" + vehicleId + ", sensorId=" + sensorId + ", metric=" + metric + ", eventTime=" + eventTime + ", watermark=" + watermark + ", numericValue=" + numericValue + "]";
  }
}
