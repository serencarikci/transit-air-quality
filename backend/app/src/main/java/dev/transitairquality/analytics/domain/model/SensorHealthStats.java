package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class SensorHealthStats {
	private final long totalRows;
	private final long validRows;
	private final Instant lastSeenAt;
	private final Double avgValue;
	private final Double stddevValue;

	public SensorHealthStats(long totalRows, long validRows, Instant lastSeenAt, Double avgValue, Double stddevValue) {
		this.totalRows = totalRows;
		this.validRows = validRows;
		this.lastSeenAt = lastSeenAt;
		this.avgValue = avgValue;
		this.stddevValue = stddevValue;
	}

	public long getTotalRows() {
		return totalRows;
	}

	public long totalRows() {
		return totalRows;
	}

	public long getValidRows() {
		return validRows;
	}

	public long validRows() {
		return validRows;
	}

	public Instant getLastSeenAt() {
		return lastSeenAt;
	}

	public Instant lastSeenAt() {
		return lastSeenAt;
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

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		SensorHealthStats other = (SensorHealthStats) o;
		return Objects.equals(this.totalRows, other.totalRows) && Objects.equals(this.validRows, other.validRows)
				&& Objects.equals(this.lastSeenAt, other.lastSeenAt) && Objects.equals(this.avgValue, other.avgValue)
				&& Objects.equals(this.stddevValue, other.stddevValue);
	}

	@Override
	public int hashCode() {
		return Objects.hash(totalRows, validRows, lastSeenAt, avgValue, stddevValue);
	}

	@Override
	public String toString() {
		return "SensorHealthStats[totalRows=" + totalRows + ", validRows=" + validRows + ", lastSeenAt=" + lastSeenAt
				+ ", avgValue=" + avgValue + ", stddevValue=" + stddevValue + "]";
	}
}
