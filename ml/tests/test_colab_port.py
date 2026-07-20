"""Tests for Colab-ported AQI, indoor features, and analysis helpers."""

from __future__ import annotations

import pandas as pd

from app.analysis import merge_on_datetime, min_max_normalize, pearson_correlation_matrix
from app.features import indoor
from app.ml.algorithms import aqi_range, build_estimator
from app.models.schemas import Algorithm


def test_aqi_range_matches_colab_thresholds() -> None:
    assert aqi_range(99.0) == "GOOD"
    assert aqi_range(98.0) == "GOOD"
    assert aqi_range(95.0) == "FAIR"
    assert aqi_range(92.0) == "POOR"
    assert aqi_range(80.0) == "UNHEALTHY"
    assert aqi_range(50.0) == "HAZARDOUS"


def test_indoor_feature_frame_columns() -> None:
    raw = indoor.generate_indoor_synthetic_dataset(n_rows=100, random_seed=7)
    features = indoor.build_indoor_feature_frame(raw)
    for column in indoor.INDOOR_FEATURE_COLUMNS:
        assert column in features.columns
    assert "airQuality" in features.columns


def test_decision_tree_and_isolation_forest_defaults() -> None:
    assert build_estimator(Algorithm.DECISION_TREE, random_seed=42).__class__.__name__ == (
        "DecisionTreeRegressor"
    )
    params = build_estimator(Algorithm.ISOLATION_FOREST, random_seed=42).get_params()
    assert params["contamination"] == 0.2
    assert params["n_estimators"] == 100


def test_analysis_helpers() -> None:
    frame = pd.DataFrame({"a": [10.0, 20.0, 30.0], "b": [1.0, 1.0, 1.0]})
    normalized = min_max_normalize(frame)
    assert normalized["a"].min() == 0.0
    assert normalized["a"].max() == 1.0
    assert (normalized["b"] == 0.0).all()

    left = pd.DataFrame(
        {
            "date_time": pd.to_datetime(["2022-08-10 10:00:00", "2022-08-10 10:01:00"]),
            "density": [0.2, 0.5],
        }
    )
    right = pd.DataFrame(
        {
            "date_time": pd.to_datetime(["2022-08-10 10:00:00", "2022-08-10 10:01:00"]),
            "co2": [400.0, 800.0],
        }
    )
    merged = merge_on_datetime(left, right)
    assert pearson_correlation_matrix(merged[["density", "co2"]]).loc["density", "co2"] > 0.9
