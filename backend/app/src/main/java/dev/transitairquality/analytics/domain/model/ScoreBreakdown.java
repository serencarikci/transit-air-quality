package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.util.List;

public class ScoreBreakdown {
	private final double score;
	private final RiskLevel level;
	private final List<RiskFactor> factors;

	public ScoreBreakdown(double score, RiskLevel level, List<RiskFactor> factors) {
		this.score = score;
		this.level = level;
		this.factors = factors;
	}

	public double getScore() {
		return score;
	}

	public double score() {
		return score;
	}

	public RiskLevel getLevel() {
		return level;
	}

	public RiskLevel level() {
		return level;
	}

	public List<RiskFactor> getFactors() {
		return factors;
	}

	public List<RiskFactor> factors() {
		return factors;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		ScoreBreakdown other = (ScoreBreakdown) o;
		return Objects.equals(this.score, other.score) && Objects.equals(this.level, other.level)
				&& Objects.equals(this.factors, other.factors);
	}

	@Override
	public int hashCode() {
		return Objects.hash(score, level, factors);
	}

	@Override
	public String toString() {
		return "ScoreBreakdown[score=" + score + ", level=" + level + ", factors=" + factors + "]";
	}

	public static ScoreBreakdown of(double score, List<RiskFactor> factors) {
		double clamped = Math.max(0, Math.min(100, score));
		return new ScoreBreakdown(clamped, RiskLevel.fromScore(clamped), factors);
	}
}
