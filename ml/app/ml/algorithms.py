"""Estimators, metrics, and AQI labels used by the ml-service.

Colab sources (`ml/files/`):
- AirQualityPredictionModel → Linear / DecisionTree / RandomForest + AQI bands
- AD_Sensor* → IsolationForest(n_estimators=100, contamination=0.2)
"""

from __future__ import annotations

from typing import Any

import numpy as np
from numpy.typing import NDArray
from sklearn.base import BaseEstimator
from sklearn.ensemble import HistGradientBoostingRegressor, IsolationForest, RandomForestRegressor
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
from sklearn.tree import DecisionTreeRegressor

from app.models.schemas import Algorithm, ModelMetrics, PredictionType

ANOMALY_ALGORITHMS = frozenset({Algorithm.ISOLATION_FOREST})


def aqi_range(air_quality: float) -> str:
    """Colab AQI bands (higher indoor air_quality score = better)."""
    if air_quality >= 98:
        return "GOOD"
    if air_quality >= 94:
        return "FAIR"
    if air_quality >= 91:
        return "POOR"
    if air_quality >= 60:
        return "UNHEALTHY"
    return "HAZARDOUS"


def default_algorithm(prediction_type: PredictionType) -> Algorithm:
    if prediction_type == PredictionType.SENSOR_ANOMALY:
        return Algorithm.ISOLATION_FOREST
    return Algorithm.RANDOM_FOREST


def is_anomaly_algorithm(algorithm: Algorithm) -> bool:
    return algorithm in ANOMALY_ALGORITHMS


def build_estimator(
    algorithm: Algorithm,
    *,
    random_seed: int,
    hyperparameters: dict[str, Any] | None = None,
) -> BaseEstimator:
    params: dict[str, Any] = dict(hyperparameters or {})

    if algorithm == Algorithm.LINEAR_REGRESSION:
        return LinearRegression(**params)
    if algorithm == Algorithm.DECISION_TREE:
        return DecisionTreeRegressor(random_state=random_seed, **params)
    if algorithm == Algorithm.RANDOM_FOREST:
        params.setdefault("n_estimators", 100)
        params.setdefault("max_depth", 10)
        return RandomForestRegressor(random_state=random_seed, **params)
    if algorithm == Algorithm.HIST_GRADIENT_BOOSTING:
        return HistGradientBoostingRegressor(random_state=random_seed, **params)
    if algorithm == Algorithm.ISOLATION_FOREST:
        params.setdefault("n_estimators", 100)
        params.setdefault("max_samples", "auto")
        params.setdefault("contamination", 0.2)
        return IsolationForest(random_state=random_seed, **params)
    raise ValueError(f"Unsupported algorithm: {algorithm}")


def compute_regression_metrics(
    y_true: NDArray[np.float64], y_pred: NDArray[np.float64]
) -> ModelMetrics:
    mae = float(mean_absolute_error(y_true, y_pred))
    rmse = float(np.sqrt(mean_squared_error(y_true, y_pred)))
    r2 = float(r2_score(y_true, y_pred))
    mape = (
        float(np.mean(np.abs((y_true - y_pred) / y_true)) * 100.0)
        if np.all(np.abs(y_true) > 1e-9)
        else None
    )
    return ModelMetrics(mae=mae, rmse=rmse, r2=r2, mape=mape)


def log_regression_metrics(metrics: ModelMetrics) -> None:
    import mlflow

    mlflow.log_metric("mae", metrics.mae)
    mlflow.log_metric("rmse", metrics.rmse)
    mlflow.log_metric("r2", metrics.r2)
    if metrics.mape is not None:
        mlflow.log_metric("mape", metrics.mape)
