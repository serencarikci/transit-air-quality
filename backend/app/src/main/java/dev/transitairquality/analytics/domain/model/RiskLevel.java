package dev.transitairquality.analytics.domain.model;

public enum RiskLevel {
	LOW, MODERATE, HIGH, CRITICAL;

	public static RiskLevel fromScore(double score) {
		if (score < 25) {
			return LOW;
		}
		if (score < 50) {
			return MODERATE;
		}
		if (score < 75) {
			return HIGH;
		}
		return CRITICAL;
	}
}
