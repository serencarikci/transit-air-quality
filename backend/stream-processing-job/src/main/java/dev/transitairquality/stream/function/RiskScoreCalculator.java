package dev.transitairquality.stream.function;

import dev.transitairquality.stream.config.JobConfig;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;

/**
 * Pure air-quality risk score calculator for a single vehicle+metric window aggregate.
 *
 * <p>{@code severity(metric, avg)} maps the metric's average reading to {@code [0, 1]} against
 * a fixed physical reference ceiling per pollutant (comparable to a WHO/EPA hazard breakpoint;
 * this is reference science data, not a tunable business policy). The pollutant-family weights
 * ({@code air.quality.risk.weight.*} in {@link JobConfig}) are the only tunable inputs: each
 * family's weight is expressed relative to the average of all three configured weights, so the
 * resulting score stays roughly in {@code [0, 1]} for the default (already-normalized) config,
 * while still reacting proportionally when an operator re-weights the families.
 */
public class RiskScoreCalculator implements Serializable {

    private static final int SCALE = 4;

    private static final Map<String, Double> SEVERITY_CEILING = Map.of(
            "CO2", 5000.0,
            "CO", 400.0,
            "SO2", 100.0,
            "O3", 100.0,
            "PM25", 500.0,
            "PM10", 600.0,
            "VOC", 2000.0
    );

    private final double co2Weight;
    private final double particulateWeight;
    private final double vocWeight;
    private final double warningThreshold;
    private final double criticalThreshold;

    public RiskScoreCalculator(JobConfig config) {
        this.co2Weight = config.airQualityRiskWeightCo2();
        this.particulateWeight = config.airQualityRiskWeightParticulate();
        this.vocWeight = config.airQualityRiskWeightVoc();
        this.warningThreshold = config.airQualityRiskThresholdWarning();
        this.criticalThreshold = config.airQualityRiskThresholdCritical();
    }

    public BigDecimal riskScore(String metric, BigDecimal avgValue) {
        if (metric == null || avgValue == null) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }
        double severity = severity(metric, avgValue.doubleValue());
        double score = clamp01(severity * relativeWeight(metric));
        return BigDecimal.valueOf(score).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public String riskLevel(BigDecimal score) {
        double value = score.doubleValue();
        if (value >= criticalThreshold) {
            return "CRITICAL";
        }
        if (value >= warningThreshold) {
            return "WARNING";
        }
        return "NORMAL";
    }

    private double severity(String metric, double value) {
        Double ceiling = SEVERITY_CEILING.get(metric.toUpperCase(Locale.ROOT));
        if (ceiling == null || ceiling <= 0) {
            return 0.0;
        }
        return clamp01(value / ceiling);
    }

    private double relativeWeight(String metric) {
        double average = (co2Weight + particulateWeight + vocWeight) / 3.0;
        if (average <= 0) {
            return 1.0;
        }
        double weight = switch (metric.toUpperCase(Locale.ROOT)) {
            case "CO2", "CO", "SO2", "O3" -> co2Weight;
            case "PM25", "PM10" -> particulateWeight;
            case "VOC" -> vocWeight;
            default -> average;
        };
        return weight / average;
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
