package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.math.BigDecimal;

public class MlPredictionResult {
	private final String modelId;
	private final BigDecimal predictedValue;
	private final String predictedLabel;

	public MlPredictionResult(String modelId, BigDecimal predictedValue, String predictedLabel) {
		this.modelId = modelId;
		this.predictedValue = predictedValue;
		this.predictedLabel = predictedLabel;
	}

	public String getModelId() {
		return modelId;
	}

	public String modelId() {
		return modelId;
	}

	public BigDecimal getPredictedValue() {
		return predictedValue;
	}

	public BigDecimal predictedValue() {
		return predictedValue;
	}

	public String getPredictedLabel() {
		return predictedLabel;
	}

	public String predictedLabel() {
		return predictedLabel;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MlPredictionResult other = (MlPredictionResult) o;
		return Objects.equals(this.modelId, other.modelId) && Objects.equals(this.predictedValue, other.predictedValue)
				&& Objects.equals(this.predictedLabel, other.predictedLabel);
	}

	@Override
	public int hashCode() {
		return Objects.hash(modelId, predictedValue, predictedLabel);
	}

	@Override
	public String toString() {
		return "MlPredictionResult[modelId=" + modelId + ", predictedValue=" + predictedValue + ", predictedLabel="
				+ predictedLabel + "]";
	}
}
