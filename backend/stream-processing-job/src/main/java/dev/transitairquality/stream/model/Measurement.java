package dev.transitairquality.stream.model;

import java.util.Objects;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class Measurement implements Serializable {
	private static final long serialVersionUID = 1L;
	private final String eventId;
	private final String vehicleId;
	private final String sensorId;
	private final String sensorModel;
	private final String metric;
	private final BigDecimal rawValue;
	private final String rawUnit;
	private final BigDecimal normalizedValue;
	private final String normalizedUnit;
	private final Instant eventTime;
	private final Instant ingestedAt;
	private final BigDecimal latitude;
	private final BigDecimal longitude;
	private final String qualityStatus;
	private final String sourceFile;
	private final Map<String, Object> metadata;

	public Measurement(String eventId, String vehicleId, String sensorId, String sensorModel, String metric,
			BigDecimal rawValue, String rawUnit, BigDecimal normalizedValue, String normalizedUnit, Instant eventTime,
			Instant ingestedAt, BigDecimal latitude, BigDecimal longitude, String qualityStatus, String sourceFile,
			Map<String, Object> metadata) {
		this.eventId = eventId;
		this.vehicleId = vehicleId;
		this.sensorId = sensorId;
		this.sensorModel = sensorModel;
		this.metric = metric;
		this.rawValue = rawValue;
		this.rawUnit = rawUnit;
		this.normalizedValue = normalizedValue;
		this.normalizedUnit = normalizedUnit;
		this.eventTime = eventTime;
		this.ingestedAt = ingestedAt;
		this.latitude = latitude;
		this.longitude = longitude;
		this.qualityStatus = qualityStatus;
		this.sourceFile = sourceFile;
		this.metadata = metadata;
	}

	public String eventId() {
		return eventId;
	}

	public String getEventId() {
		return eventId;
	}

	public String vehicleId() {
		return vehicleId;
	}

	public String getVehicleId() {
		return vehicleId;
	}

	public String sensorId() {
		return sensorId;
	}

	public String getSensorId() {
		return sensorId;
	}

	public String sensorModel() {
		return sensorModel;
	}

	public String getSensorModel() {
		return sensorModel;
	}

	public String metric() {
		return metric;
	}

	public String getMetric() {
		return metric;
	}

	public BigDecimal rawValue() {
		return rawValue;
	}

	public BigDecimal getRawValue() {
		return rawValue;
	}

	public String rawUnit() {
		return rawUnit;
	}

	public String getRawUnit() {
		return rawUnit;
	}

	public BigDecimal normalizedValue() {
		return normalizedValue;
	}

	public BigDecimal getNormalizedValue() {
		return normalizedValue;
	}

	public String normalizedUnit() {
		return normalizedUnit;
	}

	public String getNormalizedUnit() {
		return normalizedUnit;
	}

	public Instant eventTime() {
		return eventTime;
	}

	public Instant getEventTime() {
		return eventTime;
	}

	public Instant ingestedAt() {
		return ingestedAt;
	}

	public Instant getIngestedAt() {
		return ingestedAt;
	}

	public BigDecimal latitude() {
		return latitude;
	}

	public BigDecimal getLatitude() {
		return latitude;
	}

	public BigDecimal longitude() {
		return longitude;
	}

	public BigDecimal getLongitude() {
		return longitude;
	}

	public String qualityStatus() {
		return qualityStatus;
	}

	public String getQualityStatus() {
		return qualityStatus;
	}

	public String sourceFile() {
		return sourceFile;
	}

	public String getSourceFile() {
		return sourceFile;
	}

	public Map<String, Object> metadata() {
		return metadata;
	}

	public Map<String, Object> getMetadata() {
		return metadata;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Measurement other = (Measurement) o;
		return Objects.equals(this.eventId, other.eventId) && Objects.equals(this.vehicleId, other.vehicleId)
				&& Objects.equals(this.sensorId, other.sensorId) && Objects.equals(this.sensorModel, other.sensorModel)
				&& Objects.equals(this.metric, other.metric) && Objects.equals(this.rawValue, other.rawValue)
				&& Objects.equals(this.rawUnit, other.rawUnit)
				&& Objects.equals(this.normalizedValue, other.normalizedValue)
				&& Objects.equals(this.normalizedUnit, other.normalizedUnit)
				&& Objects.equals(this.eventTime, other.eventTime) && Objects.equals(this.ingestedAt, other.ingestedAt)
				&& Objects.equals(this.latitude, other.latitude) && Objects.equals(this.longitude, other.longitude)
				&& Objects.equals(this.qualityStatus, other.qualityStatus)
				&& Objects.equals(this.sourceFile, other.sourceFile) && Objects.equals(this.metadata, other.metadata);
	}

	@Override
	public int hashCode() {
		return Objects.hash(eventId, vehicleId, sensorId, sensorModel, metric, rawValue, rawUnit, normalizedValue,
				normalizedUnit, eventTime, ingestedAt, latitude, longitude, qualityStatus, sourceFile, metadata);
	}

	@Override
	public String toString() {
		return "Measurement[" + "eventId=" + eventId + ", " + "vehicleId=" + vehicleId + ", " + "sensorId=" + sensorId
				+ ", " + "sensorModel=" + sensorModel + ", " + "metric=" + metric + ", " + "rawValue=" + rawValue + ", "
				+ "rawUnit=" + rawUnit + ", " + "normalizedValue=" + normalizedValue + ", " + "normalizedUnit="
				+ normalizedUnit + ", " + "eventTime=" + eventTime + ", " + "ingestedAt=" + ingestedAt + ", "
				+ "latitude=" + latitude + ", " + "longitude=" + longitude + ", " + "qualityStatus=" + qualityStatus
				+ ", " + "sourceFile=" + sourceFile + ", " + "metadata=" + metadata + "]";
	}

	public Measurement withNormalized(BigDecimal normalizedValue, String normalizedUnit) {
		return new Measurement(eventId, vehicleId, sensorId, sensorModel, metric, rawValue, rawUnit, normalizedValue,
				normalizedUnit, eventTime, ingestedAt, latitude, longitude, qualityStatus, sourceFile, metadata);
	}

	public Measurement withQualityStatus(String newStatus) {
		return new Measurement(eventId, vehicleId, sensorId, sensorModel, metric, rawValue, rawUnit, normalizedValue,
				normalizedUnit, eventTime, ingestedAt, latitude, longitude, newStatus, sourceFile, metadata);
	}

	public BigDecimal effectiveValue() {
		return normalizedValue != null ? normalizedValue : rawValue;
	}

	public String effectiveUnit() {
		return normalizedUnit != null ? normalizedUnit : rawUnit;
	}
}
