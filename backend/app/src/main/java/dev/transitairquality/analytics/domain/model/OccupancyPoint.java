package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class OccupancyPoint {
	private final Instant bucket;
	private final String vehicleId;
	private final Double avgOccupancyRatio;
	private final Integer maxOccupancyCount;
	private final long observationCount;

	public OccupancyPoint(Instant bucket, String vehicleId, Double avgOccupancyRatio, Integer maxOccupancyCount,
			long observationCount) {
		this.bucket = bucket;
		this.vehicleId = vehicleId;
		this.avgOccupancyRatio = avgOccupancyRatio;
		this.maxOccupancyCount = maxOccupancyCount;
		this.observationCount = observationCount;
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

	public Double getAvgOccupancyRatio() {
		return avgOccupancyRatio;
	}

	public Double avgOccupancyRatio() {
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

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		OccupancyPoint other = (OccupancyPoint) o;
		return Objects.equals(this.bucket, other.bucket) && Objects.equals(this.vehicleId, other.vehicleId)
				&& Objects.equals(this.avgOccupancyRatio, other.avgOccupancyRatio)
				&& Objects.equals(this.maxOccupancyCount, other.maxOccupancyCount)
				&& Objects.equals(this.observationCount, other.observationCount);
	}

	@Override
	public int hashCode() {
		return Objects.hash(bucket, vehicleId, avgOccupancyRatio, maxOccupancyCount, observationCount);
	}

	@Override
	public String toString() {
		return "OccupancyPoint[bucket=" + bucket + ", vehicleId=" + vehicleId + ", avgOccupancyRatio="
				+ avgOccupancyRatio + ", maxOccupancyCount=" + maxOccupancyCount + ", observationCount="
				+ observationCount + "]";
	}
}
