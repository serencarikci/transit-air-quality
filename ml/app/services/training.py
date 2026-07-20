"""Training job orchestration: data prep, time-based split, MLflow, registry."""

from __future__ import annotations

import subprocess
import uuid
from dataclasses import dataclass
from datetime import datetime, timezone

import mlflow
import mlflow.sklearn
import numpy as np
import pandas as pd
from sklearn.base import BaseEstimator

from app.core.config import Settings
from app.features import builder
from app.features import indoor as indoor_features
from app.ml import algorithms
from app.models.schemas import (
    Algorithm,
    ModelMetrics,
    PredictionType,
    TrainingJobRequest,
    TrainingJobResponse,
    TrainingJobStatus,
)
from app.services.registry import ModelRegistry


class TrainingJobNotFoundError(Exception):
    """Raised when a requested training job id does not exist."""


@dataclass
class _JobRecord:
    id: str
    status: TrainingJobStatus
    prediction_type: PredictionType
    algorithm: Algorithm
    created_at: datetime
    started_at: datetime | None = None
    completed_at: datetime | None = None
    model_id: str | None = None
    model_version: str | None = None
    metrics: ModelMetrics | None = None
    error_message: str | None = None


def _git_commit() -> str | None:
    try:
        result = subprocess.run(
            ["git", "rev-parse", "--short", "HEAD"],
            capture_output=True,
            text=True,
            timeout=2,
            check=False,
        )
    except OSError:
        return None
    return result.stdout.strip() or None


class TrainingService:
    def __init__(self, *, settings: Settings, registry: ModelRegistry):
        self._settings = settings
        self._registry = registry
        self._jobs: dict[str, _JobRecord] = {}
        try:
            mlflow.set_experiment(settings.mlflow_experiment_name)
        except Exception:
            pass

    def submit(self, request: TrainingJobRequest) -> TrainingJobResponse:
        algorithm = request.algorithm or algorithms.default_algorithm(request.prediction_type)
        random_seed = (
            request.random_seed if request.random_seed is not None else self._settings.random_seed
        )
        job = _JobRecord(
            id=uuid.uuid4().hex,
            status=TrainingJobStatus.PENDING,
            prediction_type=request.prediction_type,
            algorithm=algorithm,
            created_at=datetime.now(timezone.utc),
        )
        self._jobs[job.id] = job
        self._run(job, request, algorithm, random_seed)
        return self._to_response(job)

    def _run(
        self,
        job: _JobRecord,
        request: TrainingJobRequest,
        algorithm: Algorithm,
        random_seed: int,
    ) -> None:
        job.status = TrainingJobStatus.RUNNING
        job.started_at = datetime.now(timezone.utc)
        try:
            features, feature_list, dataset_version, time_col, target_col = self._prepare_dataset(
                request, random_seed
            )

            with mlflow.start_run(run_name=f"{request.prediction_type.value}-{job.id[:8]}"):
                mlflow.log_param("prediction_type", request.prediction_type.value)
                mlflow.log_param("algorithm", algorithm.value)
                mlflow.log_param("random_seed", random_seed)
                mlflow.log_param("dataset_size", request.dataset_size)
                mlflow.log_param("test_size", request.test_size)

                if algorithms.is_anomaly_algorithm(algorithm):
                    estimator, metrics_model = self._fit_anomaly(
                        features, algorithm, random_seed, request, feature_list, time_col
                    )
                else:
                    estimator, metrics_model = self._fit_regression(
                        features,
                        algorithm,
                        random_seed,
                        request,
                        feature_list=feature_list,
                        target_col=target_col,
                        time_col=time_col,
                        prediction_type=request.prediction_type,
                    )
                    algorithms.log_regression_metrics(metrics_model)

                mlflow.sklearn.log_model(estimator, artifact_path="model")
                training_completed_at = datetime.now(timezone.utc)
                summary = self._registry.register(
                    estimator=estimator,
                    model_name=request.model_name
                    or f"{request.prediction_type.value.lower()}-{algorithm.value.lower()}",
                    prediction_type=request.prediction_type,
                    algorithm=algorithm,
                    feature_list=feature_list,
                    metrics=metrics_model,
                    dataset_version=dataset_version,
                    training_started_at=job.started_at,
                    training_completed_at=training_completed_at,
                    git_commit=_git_commit(),
                )

            job.status = TrainingJobStatus.COMPLETED
            job.completed_at = training_completed_at
            job.model_id = summary.model_id
            job.model_version = summary.model_version
            job.metrics = metrics_model
        except Exception as exc:
            job.status = TrainingJobStatus.FAILED
            job.completed_at = datetime.now(timezone.utc)
            job.error_message = str(exc)

    @staticmethod
    def _prepare_dataset(
        request: TrainingJobRequest, random_seed: int
    ) -> tuple[pd.DataFrame, list[str], str, str, str | None]:
        if request.prediction_type == PredictionType.INDOOR_AIR_QUALITY:
            raw = indoor_features.generate_indoor_synthetic_dataset(
                n_rows=request.dataset_size, random_seed=random_seed
            )
            features = indoor_features.build_indoor_feature_frame(raw)
            return (
                features,
                list(indoor_features.INDOOR_FEATURE_COLUMNS),
                f"indoor-synthetic-{request.dataset_size}-{random_seed}",
                "date_time",
                indoor_features.INDOOR_TARGET_COLUMN,
            )

        raw = builder.generate_synthetic_dataset(
            request.prediction_type, n_rows=request.dataset_size, random_seed=random_seed
        )
        features = builder.build_feature_frame(raw)
        return (
            features,
            list(builder.FEATURE_COLUMNS),
            f"synthetic-{request.dataset_size}-{random_seed}",
            "eventTime",
            builder.TARGET_COLUMN,
        )

    @staticmethod
    def _fit_regression(
        features: pd.DataFrame,
        algorithm: Algorithm,
        random_seed: int,
        request: TrainingJobRequest,
        *,
        feature_list: list[str],
        target_col: str | None,
        time_col: str,
        prediction_type: PredictionType,
    ) -> tuple[BaseEstimator, ModelMetrics]:
        if prediction_type == PredictionType.INDOOR_AIR_QUALITY:
            if target_col is None or target_col not in features.columns:
                raise ValueError("Indoor feature frame missing airQuality target")
            labeled = features.dropna(subset=[target_col])
        else:
            assert target_col is not None
            target = builder.build_targets(features, prediction_type)
            labeled = features.assign(**{target_col: target}).dropna(subset=[target_col])

        train_df, test_df = builder.time_based_split(
            labeled, time_col=time_col, test_size=request.test_size
        )
        x_train = train_df[feature_list].to_numpy()
        y_train = train_df[target_col].to_numpy()
        x_test = test_df[feature_list].to_numpy()
        y_test = test_df[target_col].to_numpy()

        estimator = algorithms.build_estimator(
            algorithm, random_seed=random_seed, hyperparameters=request.hyperparameters
        )
        estimator.fit(x_train, y_train)
        return estimator, algorithms.compute_regression_metrics(y_test, estimator.predict(x_test))

    @staticmethod
    def _fit_anomaly(
        features: pd.DataFrame,
        algorithm: Algorithm,
        random_seed: int,
        request: TrainingJobRequest,
        feature_list: list[str],
        time_col: str,
    ) -> tuple[BaseEstimator, None]:
        train_df, test_df = builder.time_based_split(
            features, time_col=time_col, test_size=request.test_size
        )
        estimator = algorithms.build_estimator(
            algorithm, random_seed=random_seed, hyperparameters=request.hyperparameters
        )
        x_train = train_df[feature_list].to_numpy()
        estimator.fit(x_train)
        x_test = test_df[feature_list].to_numpy()
        if len(x_test):
            mlflow.log_metric("test_anomaly_rate", float(np.mean(estimator.predict(x_test) == -1)))
        return estimator, None

    def get(self, job_id: str) -> TrainingJobResponse:
        try:
            job = self._jobs[job_id]
        except KeyError as exc:
            raise TrainingJobNotFoundError(job_id) from exc
        return self._to_response(job)

    @staticmethod
    def _to_response(job: _JobRecord) -> TrainingJobResponse:
        return TrainingJobResponse(
            id=job.id,
            status=job.status,
            predictionType=job.prediction_type,
            algorithm=job.algorithm,
            modelId=job.model_id,
            modelVersion=job.model_version,
            createdAt=job.created_at,
            startedAt=job.started_at,
            completedAt=job.completed_at,
            metrics=job.metrics,
            errorMessage=job.error_message,
        )
