package dev.transitairquality.analytics.domain.model;

/**
 * Risk / health banding shared by air-quality risk scores and sensor health scores.
 * Ranges: 0-24 LOW, 25-49 MODERATE, 50-74 HIGH, 75-100 CRITICAL.
 */
public enum RiskLevel {
    LOW,
    MODERATE,
    HIGH,
    CRITICAL;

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
