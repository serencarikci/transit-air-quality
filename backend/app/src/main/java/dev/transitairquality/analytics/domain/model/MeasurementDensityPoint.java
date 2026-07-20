package dev.transitairquality.analytics.domain.model;

import java.util.Objects;

public class MeasurementDensityPoint {
	private final String vehicleId;
	private final String sensorId;
	private final String metric;
	private final long sampleCount;
	private final long expectedCount;
	private final double densityRatio;

	public MeasurementDensityPoint(String vehicleId, String sensorId, String metric, long sampleCount,
			long expectedCount, double densityRatio) {
		this.vehicleId = vehicleId;
		this.sensorId = sensorId;
		this.metric = metric;
		this.sampleCount = sampleCount;
		this.expectedCount = expectedCount;
		this.densityRatio = densityRatio;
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

	public long getSampleCount() {
		return sampleCount;
	}

	public long sampleCount() {
		return sampleCount;
	}

	public long getExpectedCount() {
		return expectedCount;
	}

	public long expectedCount() {
		return expectedCount;
	}

	public double getDensityRatio() {
		return densityRatio;
	}

	public double densityRatio() {
		return densityRatio;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MeasurementDensityPoint other = (MeasurementDensityPoint) o;
		return Objects.equals(this.vehicleId, other.vehicleId) && Objects.equals(this.sensorId, other.sensorId)
				&& Objects.equals(this.metric, other.metric) && Objects.equals(this.sampleCount, other.sampleCount)
				&& Objects.equals(this.expectedCount, other.expectedCount)
				&& Objects.equals(this.densityRatio, other.densityRatio);
	}

	@Override
	public int hashCode() {
		return Objects.hash(vehicleId, sensorId, metric, sampleCount, expectedCount, densityRatio);
	}

	@Override
	public String toString() {
		return "MeasurementDensityPoint[vehicleId=" + vehicleId + ", sensorId=" + sensorId + ", metric=" + metric
				+ ", sampleCount=" + sampleCount + ", expectedCount=" + expectedCount + ", densityRatio=" + densityRatio
				+ "]";
	}
}
