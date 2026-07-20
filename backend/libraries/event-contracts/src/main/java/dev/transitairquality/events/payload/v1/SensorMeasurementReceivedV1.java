package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class SensorMeasurementReceivedV1 {
  private final String eventId;
  private final String vehicleId;
  private final String sensorId;
  private final String sensorModel;
  private final String metric;
  private final BigDecimal numericValue;
  private final String unit;
  private final Instant eventTime;
  private final Instant ingestedAt;
  private final BigDecimal latitude;
  private final BigDecimal longitude;
  private final String sourceFile;
  private final Map<String, Object> metadata;

  public SensorMeasurementReceivedV1(String eventId, String vehicleId, String sensorId, String sensorModel, String metric, BigDecimal numericValue, String unit, Instant eventTime, Instant ingestedAt, BigDecimal latitude, BigDecimal longitude, String sourceFile, Map<String, Object> metadata) {
    this.eventId = eventId;
    this.vehicleId = vehicleId;
    this.sensorId = sensorId;
    this.sensorModel = sensorModel;
    this.metric = metric;
    this.numericValue = numericValue;
    this.unit = unit;
    this.eventTime = eventTime;
    this.ingestedAt = ingestedAt;
    this.latitude = latitude;
    this.longitude = longitude;
    this.sourceFile = sourceFile;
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

  public Instant getIngestedAt() {
    return ingestedAt;
  }

  public Instant ingestedAt() {
    return ingestedAt;
  }

  public BigDecimal getLatitude() {
    return latitude;
  }

  public BigDecimal latitude() {
    return latitude;
  }

  public BigDecimal getLongitude() {
    return longitude;
  }

  public BigDecimal longitude() {
    return longitude;
  }

  public String getSourceFile() {
    return sourceFile;
  }

  public String sourceFile() {
    return sourceFile;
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
    SensorMeasurementReceivedV1 other = (SensorMeasurementReceivedV1) o;
    return Objects.equals(this.eventId, other.eventId) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.sensorId, other.sensorId) &&
        Objects.equals(this.sensorModel, other.sensorModel) &&
        Objects.equals(this.metric, other.metric) &&
        Objects.equals(this.numericValue, other.numericValue) &&
        Objects.equals(this.unit, other.unit) &&
        Objects.equals(this.eventTime, other.eventTime) &&
        Objects.equals(this.ingestedAt, other.ingestedAt) &&
        Objects.equals(this.latitude, other.latitude) &&
        Objects.equals(this.longitude, other.longitude) &&
        Objects.equals(this.sourceFile, other.sourceFile) &&
        Objects.equals(this.metadata, other.metadata);
  }

  @Override
  public int hashCode() {
    return Objects.hash(eventId, vehicleId, sensorId, sensorModel, metric, numericValue, unit, eventTime, ingestedAt, latitude, longitude, sourceFile, metadata);
  }

  @Override
  public String toString() {
    return "SensorMeasurementReceivedV1[eventId=" + eventId + ", vehicleId=" + vehicleId + ", sensorId=" + sensorId + ", sensorModel=" + sensorModel + ", metric=" + metric + ", numericValue=" + numericValue + ", unit=" + unit + ", eventTime=" + eventTime + ", ingestedAt=" + ingestedAt + ", latitude=" + latitude + ", longitude=" + longitude + ", sourceFile=" + sourceFile + ", metadata=" + metadata + "]";
  }
}
