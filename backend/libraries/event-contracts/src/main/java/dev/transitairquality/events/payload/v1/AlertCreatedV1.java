package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.time.Instant;

public class AlertCreatedV1 {
  private final String alertId;
  private final String alertType;
  private final String severity;
  private final String vehicleId;
  private final String sensorId;
  private final String title;
  private final String message;
  private final Instant raisedAt;

  public AlertCreatedV1(String alertId, String alertType, String severity, String vehicleId, String sensorId, String title, String message, Instant raisedAt) {
    this.alertId = alertId;
    this.alertType = alertType;
    this.severity = severity;
    this.vehicleId = vehicleId;
    this.sensorId = sensorId;
    this.title = title;
    this.message = message;
    this.raisedAt = raisedAt;
  }

  public String getAlertId() {
    return alertId;
  }

  public String alertId() {
    return alertId;
  }

  public String getAlertType() {
    return alertType;
  }

  public String alertType() {
    return alertType;
  }

  public String getSeverity() {
    return severity;
  }

  public String severity() {
    return severity;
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

  public String getTitle() {
    return title;
  }

  public String title() {
    return title;
  }

  public String getMessage() {
    return message;
  }

  public String message() {
    return message;
  }

  public Instant getRaisedAt() {
    return raisedAt;
  }

  public Instant raisedAt() {
    return raisedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    AlertCreatedV1 other = (AlertCreatedV1) o;
    return Objects.equals(this.alertId, other.alertId) &&
        Objects.equals(this.alertType, other.alertType) &&
        Objects.equals(this.severity, other.severity) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.sensorId, other.sensorId) &&
        Objects.equals(this.title, other.title) &&
        Objects.equals(this.message, other.message) &&
        Objects.equals(this.raisedAt, other.raisedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(alertId, alertType, severity, vehicleId, sensorId, title, message, raisedAt);
  }

  @Override
  public String toString() {
    return "AlertCreatedV1[alertId=" + alertId + ", alertType=" + alertType + ", severity=" + severity + ", vehicleId=" + vehicleId + ", sensorId=" + sensorId + ", title=" + title + ", message=" + message + ", raisedAt=" + raisedAt + "]";
  }
}
