"""Pydantic v2 request/response models and shared enums for the ml-service API.

Field aliases use camelCase to stay consistent with the event contracts and
`model_versions` / `predictions` table columns used by the rest of the
TransitAirQuality platform (see `libraries/domain-model` and
`infrastructure/postgres/migrations`).
"""

from __future__ import annotations

from datetime import datetime
from enum import Enum
from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, Field


class PredictionType(str, Enum):
    NEXT_15_MINUTE_CO2 = "NEXT_15_MINUTE_CO2"
    NEXT_STOP_OCCUPANCY = "NEXT_STOP_OCCUPANCY"
    AIR_QUALITY_RISK = "AIR_QUALITY_RISK"
    SENSOR_ANOMALY = "SENSOR_ANOMALY"
    # Colab AirQualityPredictionModel: predict indoor air_quality from IoT metrics
    INDOOR_AIR_QUALITY = "INDOOR_AIR_QUALITY"


class Algorithm(str, Enum):
    LINEAR_REGRESSION = "LINEAR_REGRESSION"
    DECISION_TREE = "DECISION_TREE"
    RANDOM_FOREST = "RANDOM_FOREST"
    HIST_GRADIENT_BOOSTING = "HIST_GRADIENT_BOOSTING"
    ISOLATION_FOREST = "ISOLATION_FOREST"


class ModelStatus(str, Enum):
    TRAINING = "TRAINING"
    TRAINED = "TRAINED"
    ACTIVE = "ACTIVE"
    RETIRED = "RETIRED"
    FAILED = "FAILED"


class TrainingJobStatus(str, Enum):
    PENDING = "PENDING"
    RUNNING = "RUNNING"
    COMPLETED = "COMPLETED"
    FAILED = "FAILED"


class CamelModel(BaseModel):
    """Base model that accepts and emits camelCase field names."""

    model_config = ConfigDict(populate_by_name=True)


class HealthResponse(CamelModel):
    status: Literal["UP"] = "UP"
    service: str
    version: str


class ModelMetrics(CamelModel):
    """Regression evaluation metrics. `mape` is omitted when any true value is zero."""

    mae: float
    rmse: float
    r2: float
    mape: float | None = None


class TrainingJobRequest(CamelModel):
    prediction_type: PredictionType = Field(alias="predictionType")
    algorithm: Algorithm | None = Field(default=None, alias="algorithm")
    model_name: str | None = Field(default=None, alias="modelName")
    dataset_size: int = Field(default=2000, ge=60, le=100_000, alias="datasetSize")
    test_size: float = Field(default=0.2, gt=0.0, lt=0.5, alias="testSize")
    random_seed: int | None = Field(default=None, alias="randomSeed")
    hyperparameters: dict[str, Any] = Field(default_factory=dict, alias="hyperparameters")


class TrainingJobResponse(CamelModel):
    id: str
    status: TrainingJobStatus
    prediction_type: PredictionType = Field(alias="predictionType")
    algorithm: Algorithm
    model_id: str | None = Field(default=None, alias="modelId")
    model_version: str | None = Field(default=None, alias="modelVersion")
    created_at: datetime = Field(alias="createdAt")
    started_at: datetime | None = Field(default=None, alias="startedAt")
    completed_at: datetime | None = Field(default=None, alias="completedAt")
    metrics: ModelMetrics | None = None
    error_message: str | None = Field(default=None, alias="errorMessage")


class ModelSummary(CamelModel):
    """Model version metadata, mirroring the `model_versions` table schema."""

    model_id: str = Field(alias="modelId")
    model_name: str = Field(alias="modelName")
    model_version: str = Field(alias="modelVersion")
    prediction_type: PredictionType = Field(alias="predictionType")
    algorithm: Algorithm
    status: ModelStatus
    training_started_at: datetime | None = Field(default=None, alias="trainingStartedAt")
    training_completed_at: datetime | None = Field(default=None, alias="trainingCompletedAt")
    dataset_version: str | None = Field(default=None, alias="datasetVersion")
    feature_list: list[str] = Field(default_factory=list, alias="featureList")
    metrics: ModelMetrics | None = None
    artifact_path: str | None = Field(default=None, alias="artifactPath")
    git_commit: str | None = Field(default=None, alias="gitCommit")


class ModelListResponse(CamelModel):
    models: list[ModelSummary]


class PredictRequest(CamelModel):
    features: dict[str, float]
    vehicle_id: str | None = Field(default=None, alias="vehicleId")


class PredictionResponse(CamelModel):
    prediction_id: str = Field(alias="predictionId")
    model_id: str = Field(alias="modelId")
    prediction_type: PredictionType = Field(alias="predictionType")
    predicted_value: float | None = Field(default=None, alias="predictedValue")
    predicted_label: str | None = Field(default=None, alias="predictedLabel")
    requested_at: datetime = Field(alias="requestedAt")
    completed_at: datetime = Field(alias="completedAt")
    features: dict[str, float]
