package dev.transitairquality.stream.function;

import dev.transitairquality.stream.config.JobConfig;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Pure sensor health score calculator: a weighted blend of three {@code [0, 1]} sub-scores.
 *
 * <ul>
 *   <li><b>Completeness</b> — observed sample count in a window vs. the count expected from
 *       {@code reference.sampling.interval.seconds}.</li>
 *   <li><b>Freshness</b> — how recently the sensor last reported, relative to
 *       {@code sensor.silence.threshold.seconds}.</li>
 *   <li><b>Stability</b> — inverse coefficient of variation of the window's readings; a sensor
 *       swinging wildly around its own mean is scored lower.</li>
 * </ul>
 *
 * <p>All three weights come from {@link JobConfig} ({@code sensor.health.weight.*}); this class
 * contains no hard-coded business thresholds beyond the {@code [0, 1]} clamp.
 */
public class SensorHealthCalculator implements Serializable {

    private final double completenessWeight;
    private final double freshnessWeight;
    private final double stabilityWeight;
    private final long silenceThresholdSeconds;

    public SensorHealthCalculator(JobConfig config) {
        this.completenessWeight = config.sensorHealthWeightCompleteness();
        this.freshnessWeight = config.sensorHealthWeightFreshness();
        this.stabilityWeight = config.sensorHealthWeightStability();
        this.silenceThresholdSeconds = config.sensorSilenceThreshold().toSeconds();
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

    public double healthScore(long actualCount, long expectedCount, long secondsSinceLastMeasurement, BigDecimal avg, BigDecimal stddev) {
        double score = completenessWeight * completenessScore(actualCount, expectedCount)
                + freshnessWeight * freshnessScore(secondsSinceLastMeasurement)
                + stabilityWeight * stabilityScore(avg, stddev);
        return clamp01(score);
    }

    /** Whether a gap of {@code secondsSinceLastMeasurement} qualifies the sensor as silent. */
    public boolean isSilent(long secondsSinceLastMeasurement) {
        return secondsSinceLastMeasurement > silenceThresholdSeconds;
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
