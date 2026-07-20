package dev.transitairquality.analytics.domain.model;

import java.util.Objects;

public class RiskFactor {
	private final String name;
	private final Double rawValue;
	private final double normalizedScore;
	private final double weight;
	private final double contribution;

	public RiskFactor(String name, Double rawValue, double normalizedScore, double weight, double contribution) {
		this.name = name;
		this.rawValue = rawValue;
		this.normalizedScore = normalizedScore;
		this.weight = weight;
		this.contribution = contribution;
	}

	public String getName() {
		return name;
	}

	public String name() {
		return name;
	}

	public Double getRawValue() {
		return rawValue;
	}

	public Double rawValue() {
		return rawValue;
	}

	public double getNormalizedScore() {
		return normalizedScore;
	}

	public double normalizedScore() {
		return normalizedScore;
	}

	public double getWeight() {
		return weight;
	}

	public double weight() {
		return weight;
	}

	public double getContribution() {
		return contribution;
	}

	public double contribution() {
		return contribution;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		RiskFactor other = (RiskFactor) o;
		return Objects.equals(this.name, other.name) && Objects.equals(this.rawValue, other.rawValue)
				&& Objects.equals(this.normalizedScore, other.normalizedScore)
				&& Objects.equals(this.weight, other.weight) && Objects.equals(this.contribution, other.contribution);
	}

	@Override
	public int hashCode() {
		return Objects.hash(name, rawValue, normalizedScore, weight, contribution);
	}

	@Override
	public String toString() {
		return "RiskFactor[name=" + name + ", rawValue=" + rawValue + ", normalizedScore=" + normalizedScore
				+ ", weight=" + weight + ", contribution=" + contribution + "]";
	}
}
