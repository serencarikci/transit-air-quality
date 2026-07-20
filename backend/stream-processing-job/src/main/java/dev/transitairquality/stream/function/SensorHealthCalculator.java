package dev.transitairquality.stream.function;

import dev.transitairquality.stream.config.JobConfig;

import java.io.Serializable;
import java.math.BigDecimal;

public class SensorHealthCalculator implements Serializable {
	private static final long serialVersionUID = 1L;

	private final double completenessWeight;
	private final double freshnessWeight;
	private final double stabilityWeight;
	private final long silenceThresholdSeconds;

	public SensorHealthCalculator(JobConfig config) {
		this.completenessWeight = config.sensorHealthWeightCompleteness();
		this.freshnessWeight = config.sensorHealthWeightFreshness();
		this.stabilityWeight = config.sensorHealthWeightStability();
		this.silenceThresholdSeconds = config.sensorSilenceThreshold().getSeconds();
	}

	public double completenessScore(long actualCount, long expectedCount) {
		if (expectedCount <= 0) {
			return 1.0;
		}
		return clamp01((double) actualCount / expectedCount);
	}

	public double freshnessScore(long secondsSinceLastMeasurement) {
		if (secondsSinceLastMeasurement <= 0) {
			return 1.0;
		}
		if (silenceThresholdSeconds <= 0) {
			return 0.0;
		}
		return clamp01(1.0 - ((double) secondsSinceLastMeasurement / silenceThresholdSeconds));
	}

	public double stabilityScore(BigDecimal avg, BigDecimal stddev) {
		if (avg == null || stddev == null || avg.doubleValue() == 0.0) {
			return 1.0;
		}
		double coefficientOfVariation = Math.abs(stddev.doubleValue() / avg.doubleValue());
		return clamp01(1.0 - Math.min(1.0, coefficientOfVariation));
	}

	public double healthScore(long actualCount, long expectedCount, long secondsSinceLastMeasurement, BigDecimal avg,
			BigDecimal stddev) {
		double score = completenessWeight * completenessScore(actualCount, expectedCount)
				+ freshnessWeight * freshnessScore(secondsSinceLastMeasurement)
				+ stabilityWeight * stabilityScore(avg, stddev);
		return clamp01(score);
	}

	public boolean isSilent(long secondsSinceLastMeasurement) {
		return secondsSinceLastMeasurement > silenceThresholdSeconds;
	}

	private static double clamp01(double value) {
		return Math.max(0.0, Math.min(1.0, value));
	}
}
