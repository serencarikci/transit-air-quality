"""Model registry serialization tests: joblib round-trip and persisted metadata schema."""

from __future__ import annotations

from datetime import datetime, timezone

import numpy as np

from app.core.config import Settings
from app.features import builder
from app.ml import algorithms
from app.models.schemas import Algorithm, ModelStatus, PredictionType
from app.services.registry import ModelRegistry


def test_registry_round_trips_estimator_predictions_via_joblib(tmp_path) -> None:
    settings = Settings(model_registry_dir=str(tmp_path / "registry"))
    registry = ModelRegistry(settings)

    raw = builder.generate_synthetic_dataset(
        PredictionType.NEXT_15_MINUTE_CO2, n_rows=200, random_seed=7
    )
    features = builder.build_feature_frame(raw)
    target = builder.build_targets(features, PredictionType.NEXT_15_MINUTE_CO2)
    labeled = features.assign(**{builder.TARGET_COLUMN: target}).dropna(subset=[builder.TARGET_COLUMN])

    x = labeled[builder.FEATURE_COLUMNS].to_numpy()
    y = labeled[builder.TARGET_COLUMN].to_numpy()

    estimator = algorithms.build_estimator(Algorithm.LINEAR_REGRESSION, random_seed=42)
    estimator.fit(x, y)
    expected_predictions = estimator.predict(x[:5])

    now = datetime.now(timezone.utc)
    summary = registry.register(
        estimator=estimator,
        model_name="test-model",
        prediction_type=PredictionType.NEXT_15_MINUTE_CO2,
        algorithm=Algorithm.LINEAR_REGRESSION,
        feature_list=list(builder.FEATURE_COLUMNS),
        metrics=algorithms.compute_regression_metrics(y[:5], expected_predictions),
        dataset_version="synthetic-200-7",
        training_started_at=now,
        training_completed_at=now,
    )

    artifact = registry.load_artifact(summary.model_id)
    np.testing.assert_allclose(artifact.estimator.predict(x[:5]), expected_predictions)
    assert artifact.feature_list == builder.FEATURE_COLUMNS
    assert artifact.prediction_type == PredictionType.NEXT_15_MINUTE_CO2
    assert artifact.algorithm == Algorithm.LINEAR_REGRESSION


def test_registry_persists_metadata_matching_model_versions_schema(tmp_path) -> None:
    settings = Settings(model_registry_dir=str(tmp_path / "registry"))
    registry = ModelRegistry(settings)

    n_features = len(builder.FEATURE_COLUMNS)
    estimator = algorithms.build_estimator(Algorithm.LINEAR_REGRESSION, random_seed=1)
    estimator.fit(np.zeros((5, n_features)), np.zeros(5))

    now = datetime.now(timezone.utc)
    summary = registry.register(
        estimator=estimator,
        model_name="meta-test",
        prediction_type=PredictionType.NEXT_15_MINUTE_CO2,
        algorithm=Algorithm.LINEAR_REGRESSION,
        feature_list=list(builder.FEATURE_COLUMNS),
        metrics=None,
        dataset_version="synthetic-5-1",
        training_started_at=now,
        training_completed_at=now,
    )

    # A freshly constructed registry pointed at the same directory must see
    # the same model -- metadata is persisted to disk, not just in memory.
    reloaded_registry = ModelRegistry(settings)
    fetched = reloaded_registry.get(summary.model_id)

    assert fetched.model_id == summary.model_id
    assert fetched.model_name == "meta-test"
    assert fetched.model_version == "1"
    assert fetched.prediction_type == PredictionType.NEXT_15_MINUTE_CO2
    assert fetched.algorithm == Algorithm.LINEAR_REGRESSION
    assert fetched.status == ModelStatus.TRAINED
    assert fetched.dataset_version == "synthetic-5-1"
    assert fetched.feature_list == builder.FEATURE_COLUMNS
    assert fetched.artifact_path is not None


def test_activate_marks_previous_active_version_retired(tmp_path) -> None:
    settings = Settings(model_registry_dir=str(tmp_path / "registry"))
    registry = ModelRegistry(settings)
    now = datetime.now(timezone.utc)

    def _register() -> str:
        n_features = len(builder.FEATURE_COLUMNS)
        estimator = algorithms.build_estimator(Algorithm.LINEAR_REGRESSION, random_seed=1)
        estimator.fit(np.zeros((5, n_features)), np.zeros(5))
        return registry.register(
            estimator=estimator,
            model_name="v",
            prediction_type=PredictionType.NEXT_15_MINUTE_CO2,
            algorithm=Algorithm.LINEAR_REGRESSION,
            feature_list=list(builder.FEATURE_COLUMNS),
            metrics=None,
            dataset_version="synthetic",
            training_started_at=now,
            training_completed_at=now,
        ).model_id

    first_id = _register()
    second_id = _register()

    registry.activate(first_id)
    registry.activate(second_id)

    assert registry.get(first_id).status == ModelStatus.RETIRED
    assert registry.get(second_id).status == ModelStatus.ACTIVE
