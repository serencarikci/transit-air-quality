package dev.transitairquality.stream.function;

import dev.transitairquality.stream.config.JobConfig;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RiskScoreCalculator implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final int SCALE = 4;

	private static final Map<String, Double> SEVERITY_CEILING;

	static {
		Map<String, Double> ceilings = new HashMap<String, Double>();
		ceilings.put("CO2", 5000.0);
		ceilings.put("CO", 400.0);
		ceilings.put("SO2", 100.0);
		ceilings.put("O3", 100.0);
		ceilings.put("PM25", 500.0);
		ceilings.put("PM10", 600.0);
		ceilings.put("VOC", 2000.0);
		SEVERITY_CEILING = Collections.unmodifiableMap(ceilings);
	}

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
		String key = metric.toUpperCase(Locale.ROOT);
		double weight;
		if ("CO2".equals(key) || "CO".equals(key) || "SO2".equals(key) || "O3".equals(key)) {
			weight = co2Weight;
		} else if ("PM25".equals(key) || "PM10".equals(key)) {
			weight = particulateWeight;
		} else if ("VOC".equals(key)) {
			weight = vocWeight;
		} else {
			weight = average;
		}
		return weight / average;
	}

	private static double clamp01(double value) {
		return Math.max(0.0, Math.min(1.0, value));
	}
}
