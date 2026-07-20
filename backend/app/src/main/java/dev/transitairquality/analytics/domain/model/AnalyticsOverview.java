package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;

public class AnalyticsOverview {
	private final Instant from;
	private final Instant to;
	private final long activeVehicles;
	private final long activeSensors;
	private final long totalMeasurements;
	private final long openAlerts;
	private final long criticalAlerts;
	private final Double avgAirQualityScore;
	private final Double avgOccupancyRatio;
	private final long dataQualityIssues;

	public AnalyticsOverview(Instant from, Instant to, long activeVehicles, long activeSensors, long totalMeasurements,
			long openAlerts, long criticalAlerts, Double avgAirQualityScore, Double avgOccupancyRatio,
			long dataQualityIssues) {
		this.from = from;
		this.to = to;
		this.activeVehicles = activeVehicles;
		this.activeSensors = activeSensors;
		this.totalMeasurements = totalMeasurements;
		this.openAlerts = openAlerts;
		this.criticalAlerts = criticalAlerts;
		this.avgAirQualityScore = avgAirQualityScore;
		this.avgOccupancyRatio = avgOccupancyRatio;
		this.dataQualityIssues = dataQualityIssues;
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

	public long getActiveVehicles() {
		return activeVehicles;
	}

	public long activeVehicles() {
		return activeVehicles;
	}

	public long getActiveSensors() {
		return activeSensors;
	}

	public long activeSensors() {
		return activeSensors;
	}

	public long getTotalMeasurements() {
		return totalMeasurements;
	}

	public long totalMeasurements() {
		return totalMeasurements;
	}

	public long getOpenAlerts() {
		return openAlerts;
	}

	public long openAlerts() {
		return openAlerts;
	}

	public long getCriticalAlerts() {
		return criticalAlerts;
	}

	public long criticalAlerts() {
		return criticalAlerts;
	}

	public Double getAvgAirQualityScore() {
		return avgAirQualityScore;
	}

	public Double avgAirQualityScore() {
		return avgAirQualityScore;
	}

	public Double getAvgOccupancyRatio() {
		return avgOccupancyRatio;
	}

	public Double avgOccupancyRatio() {
		return avgOccupancyRatio;
	}

	public long getDataQualityIssues() {
		return dataQualityIssues;
	}

	public long dataQualityIssues() {
		return dataQualityIssues;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		AnalyticsOverview other = (AnalyticsOverview) o;
		return Objects.equals(this.from, other.from) && Objects.equals(this.to, other.to)
				&& Objects.equals(this.activeVehicles, other.activeVehicles)
				&& Objects.equals(this.activeSensors, other.activeSensors)
				&& Objects.equals(this.totalMeasurements, other.totalMeasurements)
				&& Objects.equals(this.openAlerts, other.openAlerts)
				&& Objects.equals(this.criticalAlerts, other.criticalAlerts)
				&& Objects.equals(this.avgAirQualityScore, other.avgAirQualityScore)
				&& Objects.equals(this.avgOccupancyRatio, other.avgOccupancyRatio)
				&& Objects.equals(this.dataQualityIssues, other.dataQualityIssues);
	}

	@Override
	public int hashCode() {
		return Objects.hash(from, to, activeVehicles, activeSensors, totalMeasurements, openAlerts, criticalAlerts,
				avgAirQualityScore, avgOccupancyRatio, dataQualityIssues);
	}

	@Override
	public String toString() {
		return "AnalyticsOverview[from=" + from + ", to=" + to + ", activeVehicles=" + activeVehicles
				+ ", activeSensors=" + activeSensors + ", totalMeasurements=" + totalMeasurements + ", openAlerts="
				+ openAlerts + ", criticalAlerts=" + criticalAlerts + ", avgAirQualityScore=" + avgAirQualityScore
				+ ", avgOccupancyRatio=" + avgOccupancyRatio + ", dataQualityIssues=" + dataQualityIssues + "]";
	}
}
