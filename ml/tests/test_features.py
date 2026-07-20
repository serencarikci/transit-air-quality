"""Feature engineering contract tests: exact column names and causal (no-lookahead) stats."""

from __future__ import annotations

import pandas as pd

from app.features import builder
from app.models.schemas import PredictionType

EXPECTED_FEATURE_COLUMNS = [
    "hourOfDay",
    "dayOfWeek",
    "vehicleIdEncoded",
    "routeIdEncoded",
    "stopIdEncoded",
    "currentCO2",
    "rollingCO2Mean5m",
    "rollingCO2Std5m",
    "currentPM25",
    "currentPM10",
    "temperature",
    "humidity",
    "currentOccupancy",
    "boardingCount",
    "previousStopOccupancy",
    "timeSinceLastMeasurement",
]


def test_feature_columns_match_exact_spec_names() -> None:
    assert builder.FEATURE_COLUMNS == EXPECTED_FEATURE_COLUMNS


def test_encode_categorical_is_deterministic_and_bounded() -> None:
    a = builder.encode_categorical("VEH-001")
    b = builder.encode_categorical("VEH-001")
    c = builder.encode_categorical("VEH-002")
    assert a == b
    assert a != c
    assert 0 <= a < builder._ENCODING_MODULUS


def test_encode_categorical_handles_none() -> None:
    assert builder.encode_categorical(None) == 0


def test_build_feature_frame_produces_every_feature_column_with_no_nulls() -> None:
    raw = builder.generate_synthetic_dataset(
        PredictionType.NEXT_15_MINUTE_CO2, n_rows=200, random_seed=1
    )
    features = builder.build_feature_frame(raw)

    for column in builder.FEATURE_COLUMNS:
        assert column in features.columns
    assert features[builder.FEATURE_COLUMNS].isna().sum().sum() == 0


def test_build_feature_frame_rejects_missing_raw_columns() -> None:
    raw = pd.DataFrame({"eventTime": [pd.Timestamp.now(tz="UTC")], "vehicleId": ["V1"]})
    try:
        builder.build_feature_frame(raw)
    except ValueError as exc:
        assert "missing" in str(exc).lower()
    else:
        raise AssertionError("expected ValueError for incomplete raw columns")


def test_rolling_co2_mean_is_causal_and_ignores_future_spike() -> None:
    raw = pd.DataFrame(
        {
            "eventTime": pd.date_range("2024-01-01", periods=6, freq="1min", tz="UTC"),
            "vehicleId": ["V1"] * 6,
            "routeId": ["R1"] * 6,
            "stopId": ["S1"] * 6,
            "co2": [400, 400, 400, 400, 1000, 1000],
            "pm25": [10.0] * 6,
            "pm10": [15.0] * 6,
            "temperature": [20.0] * 6,
            "humidity": [50.0] * 6,
            "occupancy": [10] * 6,
            "boardingCount": [1] * 6,
        }
    )
    features = builder.build_feature_frame(raw)

    # Row index 3 (the 4th minute) must not "see" the CO2 spike two minutes later.
    assert features.loc[3, "rollingCO2Mean5m"] == 400.0
    assert features.loc[3, "rollingCO2Std5m"] == 0.0


def test_time_since_last_measurement_is_zero_for_first_reading_per_vehicle() -> None:
    raw = builder.generate_synthetic_dataset(
        PredictionType.NEXT_15_MINUTE_CO2, n_rows=300, random_seed=3
    )
    features = builder.build_feature_frame(raw)
    first_per_vehicle = features.sort_values("eventTime").groupby("vehicleId").head(1)
    assert (first_per_vehicle["timeSinceLastMeasurement"] == 0.0).all()


def test_hour_of_day_and_day_of_week_are_within_valid_ranges() -> None:
    raw = builder.generate_synthetic_dataset(
        PredictionType.NEXT_15_MINUTE_CO2, n_rows=500, random_seed=2
    )
    features = builder.build_feature_frame(raw)
    assert features["hourOfDay"].between(0, 23).all()
    assert features["dayOfWeek"].between(0, 6).all()


def test_build_targets_rejects_sensor_anomaly() -> None:
    raw = builder.generate_synthetic_dataset(PredictionType.SENSOR_ANOMALY, n_rows=100, random_seed=4)
    features = builder.build_feature_frame(raw)
    try:
        builder.build_targets(features, PredictionType.SENSOR_ANOMALY)
    except ValueError:
        pass
    else:
        raise AssertionError("expected ValueError for unsupervised prediction type")


def test_next_15_minute_co2_target_looks_only_forward() -> None:
    raw = builder.generate_synthetic_dataset(
        PredictionType.NEXT_15_MINUTE_CO2, n_rows=200, random_seed=5, n_vehicles=1
    )
    features = builder.build_feature_frame(raw)
    target = builder.build_targets(features, PredictionType.NEXT_15_MINUTE_CO2)

    assert target.iloc[0] == features.iloc[builder.FUTURE_WINDOW_ROWS]["currentCO2"]
    # The last FUTURE_WINDOW_ROWS rows have no future value yet and must be NaN.
    assert target.iloc[-builder.FUTURE_WINDOW_ROWS :].isna().all()
