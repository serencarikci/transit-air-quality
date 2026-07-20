package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;

public class PredictionCompletedV1 {
  private final String predictionId;
  private final String predictionType;
  private final String modelId;
  private final String vehicleId;
  private final BigDecimal predictedValue;
  private final String predictedLabel;
  private final Instant completedAt;

  public PredictionCompletedV1(String predictionId, String predictionType, String modelId, String vehicleId, BigDecimal predictedValue, String predictedLabel, Instant completedAt) {
    this.predictionId = predictionId;
    this.predictionType = predictionType;
    this.modelId = modelId;
    this.vehicleId = vehicleId;
    this.predictedValue = predictedValue;
    this.predictedLabel = predictedLabel;
    this.completedAt = completedAt;
  }

  public String getPredictionId() {
    return predictionId;
  }

  public String predictionId() {
    return predictionId;
  }

  public String getPredictionType() {
    return predictionType;
  }

  public String predictionType() {
    return predictionType;
  }

  public String getModelId() {
    return modelId;
  }

  public String modelId() {
    return modelId;
  }

  public String getVehicleId() {
    return vehicleId;
  }

  public String vehicleId() {
    return vehicleId;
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

  public Instant getCompletedAt() {
    return completedAt;
  }

  public Instant completedAt() {
    return completedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PredictionCompletedV1 other = (PredictionCompletedV1) o;
    return Objects.equals(this.predictionId, other.predictionId) &&
        Objects.equals(this.predictionType, other.predictionType) &&
        Objects.equals(this.modelId, other.modelId) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.predictedValue, other.predictedValue) &&
        Objects.equals(this.predictedLabel, other.predictedLabel) &&
        Objects.equals(this.completedAt, other.completedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(predictionId, predictionType, modelId, vehicleId, predictedValue, predictedLabel, completedAt);
  }

  @Override
  public String toString() {
    return "PredictionCompletedV1[predictionId=" + predictionId + ", predictionType=" + predictionType + ", modelId=" + modelId + ", vehicleId=" + vehicleId + ", predictedValue=" + predictedValue + ", predictedLabel=" + predictedLabel + ", completedAt=" + completedAt + "]";
  }
}
