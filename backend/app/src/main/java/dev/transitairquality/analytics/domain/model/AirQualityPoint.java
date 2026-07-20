package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class AirQualityPoint {
	private final Instant bucket;
	private final String vehicleId;
	private final String metric;
	private final Double avgValue;
	private final Double maxValue;
	private final long sampleCount;

	public AirQualityPoint(Instant bucket, String vehicleId, String metric, Double avgValue, Double maxValue,
			long sampleCount) {
		this.bucket = bucket;
		this.vehicleId = vehicleId;
		this.metric = metric;
		this.avgValue = avgValue;
		this.maxValue = maxValue;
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

	public String getMetric() {
		return metric;
	}

	public String metric() {
		return metric;
	}

	public Double getAvgValue() {
		return avgValue;
	}

	public Double avgValue() {
		return avgValue;
	}

	public Double getMaxValue() {
		return maxValue;
	}

	public Double maxValue() {
		return maxValue;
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
		AirQualityPoint other = (AirQualityPoint) o;
		return Objects.equals(this.bucket, other.bucket) && Objects.equals(this.vehicleId, other.vehicleId)
				&& Objects.equals(this.metric, other.metric) && Objects.equals(this.avgValue, other.avgValue)
				&& Objects.equals(this.maxValue, other.maxValue) && Objects.equals(this.sampleCount, other.sampleCount);
	}

	@Override
	public int hashCode() {
		return Objects.hash(bucket, vehicleId, metric, avgValue, maxValue, sampleCount);
	}

	@Override
	public String toString() {
		return "AirQualityPoint[bucket=" + bucket + ", vehicleId=" + vehicleId + ", metric=" + metric + ", avgValue="
				+ avgValue + ", maxValue=" + maxValue + ", sampleCount=" + sampleCount + "]";
	}
}
