"""Inference over registered models.

Never fabricates a result: an unknown model id is a 404 (handled by the
caller catching `ModelNotFoundError` from the registry), and a model that
exists but cannot currently serve predictions, or a request missing required
features, raises one of the errors below so the API layer can return a 400.
"""

from __future__ import annotations

import uuid
from datetime import datetime, timezone

import numpy as np

from app.features.builder import FEATURE_COLUMNS
from app.ml.algorithms import aqi_range
from app.models.schemas import ModelStatus, PredictionResponse, PredictionType, PredictRequest
from app.services.registry import ModelRegistry

_SERVABLE_STATUSES = frozenset({ModelStatus.TRAINED, ModelStatus.ACTIVE})

_RISK_THRESHOLDS: tuple[tuple[float, str], ...] = (
    (33.0, "LOW"),
    (66.0, "MODERATE"),
    (float("inf"), "HIGH"),
)


class InvalidPredictionRequestError(Exception):
    """Raised when the request body does not satisfy the model's feature contract."""


class ModelNotPredictableError(Exception):
    """Raised when a model exists but is not in a servable state (e.g. FAILED)."""


def _risk_label(score: float) -> str:
    for threshold, label in _RISK_THRESHOLDS:
        if score <= threshold:
            return label
    return "HIGH"  # pragma: no cover - unreachable, last threshold is inf


class PredictionService:
    def __init__(self, *, registry: ModelRegistry):
        self._registry = registry

    def predict(self, model_id: str, request: PredictRequest) -> PredictionResponse:
        summary = self._registry.get(model_id)  # raises ModelNotFoundError if missing

        if summary.status not in _SERVABLE_STATUSES:
            raise ModelNotPredictableError(
                f"Model '{model_id}' is in status {summary.status.value} and cannot serve predictions"
            )

        feature_list = summary.feature_list or list(FEATURE_COLUMNS)
        missing = [name for name in feature_list if name not in request.features]
        if missing:
            raise InvalidPredictionRequestError(f"Missing required features: {', '.join(missing)}")

        artifact = self._registry.load_artifact(model_id)
        vector = np.array([[request.features[name] for name in feature_list]], dtype=float)

        requested_at = datetime.now(timezone.utc)
        predicted_label: str | None = None

        if summary.prediction_type == PredictionType.SENSOR_ANOMALY:
            raw_prediction = artifact.estimator.predict(vector)[0]
            predicted_value = float(artifact.estimator.decision_function(vector)[0])
            predicted_label = "ANOMALY" if raw_prediction == -1 else "NORMAL"
        else:
            predicted_value = float(artifact.estimator.predict(vector)[0])
            if summary.prediction_type == PredictionType.AIR_QUALITY_RISK:
                predicted_label = _risk_label(predicted_value)
            elif summary.prediction_type == PredictionType.INDOOR_AIR_QUALITY:
                predicted_label = aqi_range(predicted_value)

        completed_at = datetime.now(timezone.utc)
        return PredictionResponse(
            predictionId=str(uuid.uuid4()),
            modelId=model_id,
            predictionType=summary.prediction_type,
            predictedValue=predicted_value,
            predictedLabel=predicted_label,
            requestedAt=requested_at,
            completedAt=completed_at,
            features=dict(request.features),
        )
