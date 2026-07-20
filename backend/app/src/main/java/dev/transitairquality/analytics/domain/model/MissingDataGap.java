package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class MissingDataGap {
	private final String sensorId;
	private final String vehicleId;
	private final Instant lastSeenAt;
	private final Instant gapStart;
	private final Instant gapEnd;
	private final long gapSeconds;

	public MissingDataGap(String sensorId, String vehicleId, Instant lastSeenAt, Instant gapStart, Instant gapEnd,
			long gapSeconds) {
		this.sensorId = sensorId;
		this.vehicleId = vehicleId;
		this.lastSeenAt = lastSeenAt;
		this.gapStart = gapStart;
		this.gapEnd = gapEnd;
		this.gapSeconds = gapSeconds;
	}

	public String getSensorId() {
		return sensorId;
	}

	public String sensorId() {
		return sensorId;
	}

	public String getVehicleId() {
		return vehicleId;
	}

	public String vehicleId() {
		return vehicleId;
	}

	public Instant getLastSeenAt() {
		return lastSeenAt;
	}

	public Instant lastSeenAt() {
		return lastSeenAt;
	}

	public Instant getGapStart() {
		return gapStart;
	}

	public Instant gapStart() {
		return gapStart;
	}

	public Instant getGapEnd() {
		return gapEnd;
	}

	public Instant gapEnd() {
		return gapEnd;
	}

	public long getGapSeconds() {
		return gapSeconds;
	}

	public long gapSeconds() {
		return gapSeconds;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MissingDataGap other = (MissingDataGap) o;
		return Objects.equals(this.sensorId, other.sensorId) && Objects.equals(this.vehicleId, other.vehicleId)
				&& Objects.equals(this.lastSeenAt, other.lastSeenAt) && Objects.equals(this.gapStart, other.gapStart)
				&& Objects.equals(this.gapEnd, other.gapEnd) && Objects.equals(this.gapSeconds, other.gapSeconds);
	}

	@Override
	public int hashCode() {
		return Objects.hash(sensorId, vehicleId, lastSeenAt, gapStart, gapEnd, gapSeconds);
	}

	@Override
	public String toString() {
		return "MissingDataGap[sensorId=" + sensorId + ", vehicleId=" + vehicleId + ", lastSeenAt=" + lastSeenAt
				+ ", gapStart=" + gapStart + ", gapEnd=" + gapEnd + ", gapSeconds=" + gapSeconds + "]";
	}
}
