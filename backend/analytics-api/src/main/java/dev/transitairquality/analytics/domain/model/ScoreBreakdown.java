package dev.transitairquality.analytics.domain.model;

import java.util.List;

/**
 * A composite 0-100 score (air-quality risk or sensor health) with an explanation of the
 * weighted factors that produced it.
 */
public record ScoreBreakdown(double score, RiskLevel level, List<RiskFactor> factors) {

    public static ScoreBreakdown of(double score, List<RiskFactor> factors) {
        double clamped = Math.max(0, Math.min(100, score));
        return new ScoreBreakdown(clamped, RiskLevel.fromScore(clamped), factors);
    }
}
