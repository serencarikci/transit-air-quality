package dev.transitairquality.stream.model;

import java.util.Objects;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class PassengerRecord implements Serializable {
	private static final long serialVersionUID = 1L;
	private final String vehicleId;
	private final String stopId;
	private final String tripId;
	private final Instant eventTime;
	private final Integer passengerRideCount;
	private final Integer boardingCount;
	private final Integer alightingCount;
	private final Integer vehicleCapacity;
	private final Integer occupancyCount;
	private final BigDecimal occupancyRatio;
	private final BigDecimal multiplier;
	private final String sourceFile;
	private final String qualityStatus;

	public PassengerRecord(String vehicleId, String stopId, String tripId, Instant eventTime,
			Integer passengerRideCount, Integer boardingCount, Integer alightingCount, Integer vehicleCapacity,
			Integer occupancyCount, BigDecimal occupancyRatio, BigDecimal multiplier, String sourceFile,
			String qualityStatus) {
		this.vehicleId = vehicleId;
		this.stopId = stopId;
		this.tripId = tripId;
		this.eventTime = eventTime;
		this.passengerRideCount = passengerRideCount;
		this.boardingCount = boardingCount;
		this.alightingCount = alightingCount;
		this.vehicleCapacity = vehicleCapacity;
		this.occupancyCount = occupancyCount;
		this.occupancyRatio = occupancyRatio;
		this.multiplier = multiplier;
		this.sourceFile = sourceFile;
		this.qualityStatus = qualityStatus;
	}

	public String vehicleId() {
		return vehicleId;
	}

	public String getVehicleId() {
		return vehicleId;
	}

	public String stopId() {
		return stopId;
	}

	public String getStopId() {
		return stopId;
	}

	public String tripId() {
		return tripId;
	}

	public String getTripId() {
		return tripId;
	}

	public Instant eventTime() {
		return eventTime;
	}

	public Instant getEventTime() {
		return eventTime;
	}

	public Integer passengerRideCount() {
		return passengerRideCount;
	}

	public Integer getPassengerRideCount() {
		return passengerRideCount;
	}

	public Integer boardingCount() {
		return boardingCount;
	}

	public Integer getBoardingCount() {
		return boardingCount;
	}

	public Integer alightingCount() {
		return alightingCount;
	}

	public Integer getAlightingCount() {
		return alightingCount;
	}

	public Integer vehicleCapacity() {
		return vehicleCapacity;
	}

	public Integer getVehicleCapacity() {
		return vehicleCapacity;
	}

	public Integer occupancyCount() {
		return occupancyCount;
	}

	public Integer getOccupancyCount() {
		return occupancyCount;
	}

	public BigDecimal occupancyRatio() {
		return occupancyRatio;
	}

	public BigDecimal getOccupancyRatio() {
		return occupancyRatio;
	}

	public BigDecimal multiplier() {
		return multiplier;
	}

	public BigDecimal getMultiplier() {
		return multiplier;
	}

	public String sourceFile() {
		return sourceFile;
	}

	public String getSourceFile() {
		return sourceFile;
	}

	public String qualityStatus() {
		return qualityStatus;
	}

	public String getQualityStatus() {
		return qualityStatus;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PassengerRecord other = (PassengerRecord) o;
		return Objects.equals(this.vehicleId, other.vehicleId) && Objects.equals(this.stopId, other.stopId)
				&& Objects.equals(this.tripId, other.tripId) && Objects.equals(this.eventTime, other.eventTime)
				&& Objects.equals(this.passengerRideCount, other.passengerRideCount)
				&& Objects.equals(this.boardingCount, other.boardingCount)
				&& Objects.equals(this.alightingCount, other.alightingCount)
				&& Objects.equals(this.vehicleCapacity, other.vehicleCapacity)
				&& Objects.equals(this.occupancyCount, other.occupancyCount)
				&& Objects.equals(this.occupancyRatio, other.occupancyRatio)
				&& Objects.equals(this.multiplier, other.multiplier)
				&& Objects.equals(this.sourceFile, other.sourceFile)
				&& Objects.equals(this.qualityStatus, other.qualityStatus);
	}

	@Override
	public int hashCode() {
		return Objects.hash(vehicleId, stopId, tripId, eventTime, passengerRideCount, boardingCount, alightingCount,
				vehicleCapacity, occupancyCount, occupancyRatio, multiplier, sourceFile, qualityStatus);
	}

	@Override
	public String toString() {
		return "PassengerRecord[" + "vehicleId=" + vehicleId + ", " + "stopId=" + stopId + ", " + "tripId=" + tripId
				+ ", " + "eventTime=" + eventTime + ", " + "passengerRideCount=" + passengerRideCount + ", "
				+ "boardingCount=" + boardingCount + ", " + "alightingCount=" + alightingCount + ", "
				+ "vehicleCapacity=" + vehicleCapacity + ", " + "occupancyCount=" + occupancyCount + ", "
				+ "occupancyRatio=" + occupancyRatio + ", " + "multiplier=" + multiplier + ", " + "sourceFile="
				+ sourceFile + ", " + "qualityStatus=" + qualityStatus + "]";
	}

	public PassengerRecord withQualityStatus(String newStatus) {
		return new PassengerRecord(vehicleId, stopId, tripId, eventTime, passengerRideCount, boardingCount,
				alightingCount, vehicleCapacity, occupancyCount, occupancyRatio, multiplier, sourceFile, newStatus);
	}
}
