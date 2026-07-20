package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class MeasurementBucket {
	private final Instant bucket;
	private final String vehicleId;
	private final String sensorId;
	private final String metric;
	private final Double minValue;
	private final Double maxValue;
	private final Double avgValue;
	private final Double stddevValue;
	private final long sampleCount;

	public MeasurementBucket(Instant bucket, String vehicleId, String sensorId, String metric, Double minValue,
			Double maxValue, Double avgValue, Double stddevValue, long sampleCount) {
		this.bucket = bucket;
		this.vehicleId = vehicleId;
		this.sensorId = sensorId;
		this.metric = metric;
		this.minValue = minValue;
		this.maxValue = maxValue;
		this.avgValue = avgValue;
		this.stddevValue = stddevValue;
		this.sampleCount = sampleCount;
	}

	public Instant getBucket() {
		return bucket;
	}

	public Instant bucket() {
		return bucket;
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

	public Double getMinValue() {
		return minValue;
	}

	public Double minValue() {
		return minValue;
	}

	public Double getMaxValue() {
		return maxValue;
	}

	public Double maxValue() {
		return maxValue;
	}

	public Double getAvgValue() {
		return avgValue;
	}

	public Double avgValue() {
		return avgValue;
	}

	public Double getStddevValue() {
		return stddevValue;
	}

	public Double stddevValue() {
		return stddevValue;
	}

	public long getSampleCount() {
		return sampleCount;
	}

	public long sampleCount() {
		return sampleCount;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MeasurementBucket other = (MeasurementBucket) o;
		return Objects.equals(this.bucket, other.bucket) && Objects.equals(this.vehicleId, other.vehicleId)
				&& Objects.equals(this.sensorId, other.sensorId) && Objects.equals(this.metric, other.metric)
				&& Objects.equals(this.minValue, other.minValue) && Objects.equals(this.maxValue, other.maxValue)
				&& Objects.equals(this.avgValue, other.avgValue) && Objects.equals(this.stddevValue, other.stddevValue)
				&& Objects.equals(this.sampleCount, other.sampleCount);
	}

	@Override
	public int hashCode() {
		return Objects.hash(bucket, vehicleId, sensorId, metric, minValue, maxValue, avgValue, stddevValue,
				sampleCount);
	}

	@Override
	public String toString() {
		return "MeasurementBucket[bucket=" + bucket + ", vehicleId=" + vehicleId + ", sensorId=" + sensorId
				+ ", metric=" + metric + ", minValue=" + minValue + ", maxValue=" + maxValue + ", avgValue=" + avgValue
				+ ", stddevValue=" + stddevValue + ", sampleCount=" + sampleCount + "]";
	}
}
