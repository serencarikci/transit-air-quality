package dev.transitairquality.analytics.domain.model;

/**
 * A single contributor to a composite {@link ScoreBreakdown}, showing the raw input,
 * its normalized 0-100 score, the configured weight, and its weighted contribution.
 */
public record RiskFactor(
        String name,
        Double rawValue,
        double normalizedScore,
        double weight,
        double contribution) {
}
