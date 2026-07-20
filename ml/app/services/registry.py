"""File-backed model registry: serializes estimators and tracks version metadata.

Metadata fields mirror the `model_versions` table used by the Java services
(`infrastructure/postgres/migrations/V1__extensions_and_core_tables.sql`) so
`modelId`, `modelVersion`, `predictionType`, `algorithm`, `metrics`,
`featureList`, `status`, `artifactPath`, and `gitCommit` mean the same thing
across the platform.
"""

from __future__ import annotations

import json
import threading
import uuid
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

import joblib
from sklearn.base import BaseEstimator

from app.core.config import Settings
from app.models.schemas import Algorithm, ModelMetrics, ModelStatus, ModelSummary, PredictionType


class ModelNotFoundError(Exception):
    """Raised when a requested model id does not exist in the registry."""


@dataclass(frozen=True)
class ModelArtifact:
    """A deserialized estimator ready for inference, plus its feature contract."""

    estimator: BaseEstimator
    feature_list: list[str]
    prediction_type: PredictionType
    algorithm: Algorithm


class ModelRegistry:
    """Registers, lists, activates, and reloads trained model versions.

    Estimators are serialized with `joblib` (the scikit-learn recommended
    format) under `model_registry_dir`; a JSON index alongside them tracks
    the version metadata so it survives process restarts.
    """

    def __init__(self, settings: Settings):
        self._dir = Path(settings.model_registry_dir)
        self._dir.mkdir(parents=True, exist_ok=True)
        self._index_path = self._dir / "registry.json"
        self._lock = threading.Lock()
        self._models: dict[str, ModelSummary] = {}
        self._load_index()

    def _load_index(self) -> None:
        if not self._index_path.exists():
            return
        raw = json.loads(self._index_path.read_text())
        for entry in raw:
            summary = ModelSummary.model_validate(entry)
            self._models[summary.model_id] = summary

    def _persist_index(self) -> None:
        payload = [m.model_dump(mode="json", by_alias=True) for m in self._models.values()]
        self._index_path.write_text(json.dumps(payload, indent=2))

    def register(
        self,
        *,
        estimator: BaseEstimator,
        model_name: str,
        prediction_type: PredictionType,
        algorithm: Algorithm,
        feature_list: list[str],
        metrics: ModelMetrics | None,
        dataset_version: str,
        training_started_at: datetime,
        training_completed_at: datetime,
        git_commit: str | None = None,
    ) -> ModelSummary:
        with self._lock:
            model_id = f"{prediction_type.value.lower().replace('_', '-')}-{uuid.uuid4().hex[:10]}"
            model_version = "1"
            artifact_path = self._dir / f"{model_id}.joblib"
            joblib.dump(estimator, artifact_path)

            summary = ModelSummary(
                modelId=model_id,
                modelName=model_name,
                modelVersion=model_version,
                predictionType=prediction_type,
                algorithm=algorithm,
                status=ModelStatus.TRAINED,
                trainingStartedAt=training_started_at,
                trainingCompletedAt=training_completed_at,
                datasetVersion=dataset_version,
                featureList=feature_list,
                metrics=metrics,
                artifactPath=str(artifact_path),
                gitCommit=git_commit,
            )
            self._models[model_id] = summary
            self._persist_index()
            return summary

    def list_models(self, prediction_type: PredictionType | None = None) -> list[ModelSummary]:
        models = list(self._models.values())
        if prediction_type is not None:
            models = [m for m in models if m.prediction_type == prediction_type]
        epoch = datetime.min.replace(tzinfo=timezone.utc)
        return sorted(models, key=lambda m: m.training_completed_at or epoch, reverse=True)

    def get(self, model_id: str) -> ModelSummary:
        try:
            return self._models[model_id]
        except KeyError as exc:
            raise ModelNotFoundError(model_id) from exc

    def activate(self, model_id: str) -> ModelSummary:
        with self._lock:
            target = self.get(model_id)
            for other_id, other in list(self._models.items()):
                if (
                    other_id != model_id
                    and other.prediction_type == target.prediction_type
                    and other.status == ModelStatus.ACTIVE
                ):
                    self._models[other_id] = other.model_copy(update={"status": ModelStatus.RETIRED})

            activated = target.model_copy(update={"status": ModelStatus.ACTIVE})
            self._models[model_id] = activated
            self._persist_index()
            return activated

    def load_artifact(self, model_id: str) -> ModelArtifact:
        summary = self.get(model_id)
        if summary.artifact_path is None or not Path(summary.artifact_path).exists():
            raise ModelNotFoundError(model_id)
        estimator: Any = joblib.load(summary.artifact_path)
        return ModelArtifact(
            estimator=estimator,
            feature_list=summary.feature_list,
            prediction_type=summary.prediction_type,
            algorithm=summary.algorithm,
        )
