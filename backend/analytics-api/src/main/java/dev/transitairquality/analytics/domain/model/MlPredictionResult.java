package dev.transitairquality.analytics.domain.model;

import java.math.BigDecimal;

/** Result returned by the ml-service prediction call. Never fabricated locally. */
public record MlPredictionResult(String modelId, BigDecimal predictedValue, String predictedLabel) {
}
