package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class SensorMeasurementValidatedV1 {
  private final String eventId;
  private final String vehicleId;
  private final String sensorId;
  private final String sensorModel;
  private final String metric;
  private final BigDecimal numericValue;
  private final String unit;
  private final Instant eventTime;
  private final String qualityStatus;
  private final Map<String, Object> metadata;

  public SensorMeasurementValidatedV1(String eventId, String vehicleId, String sensorId, String sensorModel, String metric, BigDecimal numericValue, String unit, Instant eventTime, String qualityStatus, Map<String, Object> metadata) {
    this.eventId = eventId;
    this.vehicleId = vehicleId;
    this.sensorId = sensorId;
    this.sensorModel = sensorModel;
    this.metric = metric;
    this.numericValue = numericValue;
    this.unit = unit;
    this.eventTime = eventTime;
    this.qualityStatus = qualityStatus;
    this.metadata = metadata;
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

  public String getSensorModel() {
    return sensorModel;
  }

  public String sensorModel() {
    return sensorModel;
  }

  public String getMetric() {
    return metric;
  }

  public String metric() {
    return metric;
  }

  public BigDecimal getNumericValue() {
    return numericValue;
  }

  public BigDecimal numericValue() {
    return numericValue;
  }

  public String getUnit() {
    return unit;
  }

  public String unit() {
    return unit;
  }

  public Instant getEventTime() {
    return eventTime;
  }

  public Instant eventTime() {
    return eventTime;
  }

  public String getQualityStatus() {
    return qualityStatus;
  }

  public String qualityStatus() {
    return qualityStatus;
  }

  public Map<String, Object> getMetadata() {
    return metadata;
  }

  public Map<String, Object> metadata() {
    return metadata;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    SensorMeasurementValidatedV1 other = (SensorMeasurementValidatedV1) o;
    return Objects.equals(this.eventId, other.eventId) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.sensorId, other.sensorId) &&
        Objects.equals(this.sensorModel, other.sensorModel) &&
        Objects.equals(this.metric, other.metric) &&
        Objects.equals(this.numericValue, other.numericValue) &&
        Objects.equals(this.unit, other.unit) &&
        Objects.equals(this.eventTime, other.eventTime) &&
        Objects.equals(this.qualityStatus, other.qualityStatus) &&
        Objects.equals(this.metadata, other.metadata);
  }

  @Override
  public int hashCode() {
    return Objects.hash(eventId, vehicleId, sensorId, sensorModel, metric, numericValue, unit, eventTime, qualityStatus, metadata);
  }

  @Override
  public String toString() {
    return "SensorMeasurementValidatedV1[eventId=" + eventId + ", vehicleId=" + vehicleId + ", sensorId=" + sensorId + ", sensorModel=" + sensorModel + ", metric=" + metric + ", numericValue=" + numericValue + ", unit=" + unit + ", eventTime=" + eventTime + ", qualityStatus=" + qualityStatus + ", metadata=" + metadata + "]";
  }
}
