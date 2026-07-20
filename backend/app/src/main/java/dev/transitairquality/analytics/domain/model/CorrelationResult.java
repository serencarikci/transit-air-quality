package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class CorrelationResult {
	private final String metricA;
	private final String metricB;
	private final String vehicleId;
	private final Instant from;
	private final Instant to;
	private final Double coefficient;
	private final long sampleSize;

	public CorrelationResult(String metricA, String metricB, String vehicleId, Instant from, Instant to,
			Double coefficient, long sampleSize) {
		this.metricA = metricA;
		this.metricB = metricB;
		this.vehicleId = vehicleId;
		this.from = from;
		this.to = to;
		this.coefficient = coefficient;
		this.sampleSize = sampleSize;
	}

	public String getMetricA() {
		return metricA;
	}

	public String metricA() {
		return metricA;
	}

	public String getMetricB() {
		return metricB;
	}

	public String metricB() {
		return metricB;
	}

	public String getVehicleId() {
		return vehicleId;
	}

	public String vehicleId() {
		return vehicleId;
	}

	public Instant getFrom() {
		return from;
	}

	public Instant from() {
		return from;
	}

	public Instant getTo() {
		return to;
	}

	public Instant to() {
		return to;
	}

	public Double getCoefficient() {
		return coefficient;
	}

	public Double coefficient() {
		return coefficient;
	}

	public long getSampleSize() {
		return sampleSize;
	}

	public long sampleSize() {
		return sampleSize;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		CorrelationResult other = (CorrelationResult) o;
		return Objects.equals(this.metricA, other.metricA) && Objects.equals(this.metricB, other.metricB)
				&& Objects.equals(this.vehicleId, other.vehicleId) && Objects.equals(this.from, other.from)
				&& Objects.equals(this.to, other.to) && Objects.equals(this.coefficient, other.coefficient)
				&& Objects.equals(this.sampleSize, other.sampleSize);
	}

	@Override
	public int hashCode() {
		return Objects.hash(metricA, metricB, vehicleId, from, to, coefficient, sampleSize);
	}

	@Override
	public String toString() {
		return "CorrelationResult[metricA=" + metricA + ", metricB=" + metricB + ", vehicleId=" + vehicleId + ", from="
				+ from + ", to=" + to + ", coefficient=" + coefficient + ", sampleSize=" + sampleSize + "]";
	}
}
