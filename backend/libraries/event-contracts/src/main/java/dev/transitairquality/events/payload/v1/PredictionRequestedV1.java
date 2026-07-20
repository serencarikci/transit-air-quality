package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.time.Instant;
import java.util.Map;

public class PredictionRequestedV1 {
  private final String predictionId;
  private final String predictionType;
  private final String vehicleId;
  private final String modelId;
  private final Instant requestedAt;
  private final Map<String, Object> features;

  public PredictionRequestedV1(String predictionId, String predictionType, String vehicleId, String modelId, Instant requestedAt, Map<String, Object> features) {
    this.predictionId = predictionId;
    this.predictionType = predictionType;
    this.vehicleId = vehicleId;
    this.modelId = modelId;
    this.requestedAt = requestedAt;
    this.features = features;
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

  public String getVehicleId() {
    return vehicleId;
  }

  public String vehicleId() {
    return vehicleId;
  }

  public String getModelId() {
    return modelId;
  }

  public String modelId() {
    return modelId;
  }

  public Instant getRequestedAt() {
    return requestedAt;
  }

  public Instant requestedAt() {
    return requestedAt;
  }

  public Map<String, Object> getFeatures() {
    return features;
  }

  public Map<String, Object> features() {
    return features;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PredictionRequestedV1 other = (PredictionRequestedV1) o;
    return Objects.equals(this.predictionId, other.predictionId) &&
        Objects.equals(this.predictionType, other.predictionType) &&
        Objects.equals(this.vehicleId, other.vehicleId) &&
        Objects.equals(this.modelId, other.modelId) &&
        Objects.equals(this.requestedAt, other.requestedAt) &&
        Objects.equals(this.features, other.features);
  }

  @Override
  public int hashCode() {
    return Objects.hash(predictionId, predictionType, vehicleId, modelId, requestedAt, features);
  }

  @Override
  public String toString() {
    return "PredictionRequestedV1[predictionId=" + predictionId + ", predictionType=" + predictionType + ", vehicleId=" + vehicleId + ", modelId=" + modelId + ", requestedAt=" + requestedAt + ", features=" + features + "]";
  }
}
