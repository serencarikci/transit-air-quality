"""Feature engineering, target construction, synthetic data, and time-based splitting.

This module produces the exact feature contract shared by every prediction
type: `FEATURE_COLUMNS`. All derived values (rolling stats, "previous stop"
lag, time deltas) only ever look *backwards* in time relative to the row
they are attached to, and supervised targets only ever look *forwards* --
this keeps the pipeline free of temporal data leakage in both directions.
"""

from __future__ import annotations

import hashlib

import numpy as np
import pandas as pd

from app.models.schemas import PredictionType

FEATURE_COLUMNS: list[str] = [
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

TARGET_COLUMN = "target"

# Synthetic data is generated on a fixed 1-minute cadence per vehicle, so a
# "15 minutes ahead" target is simply a 15-row forward shift within a vehicle.
FUTURE_WINDOW_ROWS = 15

_ENCODING_MODULUS = 9_973  # small prime keeps hashed ids compact and deterministic

_RAW_COLUMN_RENAME = {
    "co2": "currentCO2",
    "pm25": "currentPM25",
    "pm10": "currentPM10",
    "occupancy": "currentOccupancy",
}

_RAW_REQUIRED_COLUMNS = [
    "eventTime",
    "vehicleId",
    "routeId",
    "stopId",
    "co2",
    "pm25",
    "pm10",
    "temperature",
    "humidity",
    "occupancy",
    "boardingCount",
]

_DEFAULT_BASE_TIME = pd.Timestamp("2024-01-01T00:00:00Z")


def encode_categorical(value: str | None) -> int:
    """Deterministically hash a categorical id into a bounded integer.

    A stable hash (rather than a fitted `LabelEncoder`) means the encoding
    never depends on the training set's category vocabulary: previously
    unseen vehicle/route/stop ids at inference time still encode consistently
    and no encoder needs to be persisted alongside the model artifact.
    """
    if value is None:
        return 0
    digest = hashlib.sha256(str(value).encode("utf-8")).hexdigest()
    return int(digest, 16) % _ENCODING_MODULUS


def _time_features(timestamps: pd.Series) -> pd.DataFrame:
    ts = pd.to_datetime(timestamps, utc=True)
    return pd.DataFrame(
        {
            "hourOfDay": ts.dt.hour.astype(float).to_numpy(),
            "dayOfWeek": ts.dt.dayofweek.astype(float).to_numpy(),
        }
    )


def _add_rolling_co2_stats(
    df: pd.DataFrame,
    *,
    time_col: str = "eventTime",
    group_col: str = "vehicleId",
    value_col: str = "currentCO2",
    window: str = "5min",
) -> pd.DataFrame:
    """Attach a causal rolling CO2 mean/std per vehicle.

    Pandas time-based rolling windows only look backwards from each row, so
    no future reading can influence a feature computed "as of now".
    """
    df = df.sort_values([group_col, time_col]).reset_index(drop=True)
    means = pd.Series(index=df.index, dtype=float)
    stds = pd.Series(index=df.index, dtype=float)
    for _, group in df.groupby(group_col):
        indexed = group.set_index(time_col)[value_col]
        rolling = indexed.rolling(window, min_periods=1)
        means.loc[group.index] = rolling.mean().to_numpy()
        stds.loc[group.index] = rolling.std(ddof=0).fillna(0.0).to_numpy()
    df["rollingCO2Mean5m"] = means
    df["rollingCO2Std5m"] = stds
    return df


def _add_time_since_last_measurement(
    df: pd.DataFrame, *, time_col: str = "eventTime", group_col: str = "vehicleId"
) -> pd.DataFrame:
    df = df.sort_values([group_col, time_col]).reset_index(drop=True)
    diffs = df.groupby(group_col)[time_col].diff().dt.total_seconds()
    df["timeSinceLastMeasurement"] = diffs.fillna(0.0)
    return df


def _add_previous_stop_occupancy(df: pd.DataFrame, *, group_col: str = "vehicleId") -> pd.DataFrame:
    previous = df.groupby(group_col)["currentOccupancy"].shift(1)
    df["previousStopOccupancy"] = previous.fillna(df["currentOccupancy"])
    return df


def build_feature_frame(raw: pd.DataFrame) -> pd.DataFrame:
    """Transform raw per-measurement rows into the model-ready feature contract.

    Expects raw columns: eventTime, vehicleId, routeId, stopId, co2, pm25,
    pm10, temperature, humidity, occupancy, boardingCount. Returns a frame
    sorted by `eventTime` containing every column in `FEATURE_COLUMNS`.
    """
    missing = [c for c in _RAW_REQUIRED_COLUMNS if c not in raw.columns]
    if missing:
        raise ValueError(f"Raw dataset is missing required columns: {missing}")

    df = raw.copy()
    df["eventTime"] = pd.to_datetime(df["eventTime"], utc=True)
    df = df.rename(columns=_RAW_COLUMN_RENAME)

    df = _add_rolling_co2_stats(df)
    df = _add_time_since_last_measurement(df)
    df = _add_previous_stop_occupancy(df)

    time_feats = _time_features(df["eventTime"]).reset_index(drop=True)
    df = df.reset_index(drop=True)
    df["hourOfDay"] = time_feats["hourOfDay"]
    df["dayOfWeek"] = time_feats["dayOfWeek"]

    df["vehicleIdEncoded"] = df["vehicleId"].map(encode_categorical).astype(float)
    df["routeIdEncoded"] = df["routeId"].map(encode_categorical).astype(float)
    df["stopIdEncoded"] = df["stopId"].map(encode_categorical).astype(float)

    numeric_columns = [
        "currentCO2",
        "currentPM25",
        "currentPM10",
        "temperature",
        "humidity",
        "currentOccupancy",
        "boardingCount",
        "previousStopOccupancy",
    ]
    for column in numeric_columns:
        df[column] = df[column].astype(float)

    return df.sort_values("eventTime").reset_index(drop=True)


def _future_mean(series: pd.Series, window: int) -> pd.Series:
    """Mean of the *next* `window` values, excluding the current row.

    Implemented by reversing the series, dropping the current value with a
    one-step shift, taking a (now causal-looking) rolling mean, then
    reversing back -- the net effect is a strictly forward-looking window.
    """
    reversed_series = series.iloc[::-1]
    future = reversed_series.shift(1).rolling(window, min_periods=1).mean()
    return future.iloc[::-1]


def build_targets(df: pd.DataFrame, prediction_type: PredictionType) -> pd.Series:
    """Construct the supervised target strictly from *future* rows per vehicle.

    Every prediction type other than SENSOR_ANOMALY (unsupervised) derives its
    label from a value that occurs after the feature row's timestamp, so the
    label can never leak into the features used to produce it. Rows near the
    end of a vehicle's series (where no future value exists yet) get `NaN`
    and must be dropped before training.
    """
    if prediction_type == PredictionType.SENSOR_ANOMALY:
        raise ValueError("SENSOR_ANOMALY is unsupervised and has no target column")

    ordered = df.sort_values(["vehicleId", "eventTime"])

    if prediction_type == PredictionType.NEXT_15_MINUTE_CO2:
        target = ordered.groupby("vehicleId")["currentCO2"].shift(-FUTURE_WINDOW_ROWS)
    elif prediction_type == PredictionType.NEXT_STOP_OCCUPANCY:
        target = ordered.groupby("vehicleId")["currentOccupancy"].shift(-1)
    elif prediction_type == PredictionType.AIR_QUALITY_RISK:
        pollutant_index = (
            ordered["currentPM25"] * 0.4 + ordered["currentPM10"] * 0.2 + ordered["currentCO2"] * 0.02
        )
        future_index = pollutant_index.groupby(ordered["vehicleId"]).transform(
            lambda s: _future_mean(s, FUTURE_WINDOW_ROWS)
        )
        target = future_index.clip(lower=0.0, upper=100.0)
    else:  # pragma: no cover - defensive, all enum members handled above
        raise ValueError(f"Unsupported prediction type: {prediction_type}")

    return target.reindex(df.index)


def time_based_split(
    df: pd.DataFrame, *, time_col: str = "eventTime", test_size: float = 0.2
) -> tuple[pd.DataFrame, pd.DataFrame]:
    """Split rows chronologically: every training row occurs strictly before every test row.

    This is deliberately NOT a random split -- shuffling would let the model
    train on rows that occur after the ones used to evaluate it, leaking
    future information into training.
    """
    if not 0.0 < test_size < 1.0:
        raise ValueError("test_size must be between 0 and 1 (exclusive)")

    ordered = df.sort_values(time_col).reset_index(drop=True)
    cutoff = int(round(len(ordered) * (1 - test_size)))
    cutoff = max(1, min(cutoff, len(ordered) - 1))
    train = ordered.iloc[:cutoff].reset_index(drop=True)
    test = ordered.iloc[cutoff:].reset_index(drop=True)
    return train, test


def generate_synthetic_dataset(
    prediction_type: PredictionType,
    *,
    n_rows: int = 2000,
    random_seed: int = 42,
    n_vehicles: int = 5,
) -> pd.DataFrame:
    """Generate a clearly SYNTHETIC per-minute sensor dataset for demos and tests.

    NOTE: this is fabricated data produced from simple deterministic daily
    patterns plus seeded noise. It is NOT derived from any real TransitAirQuality
    fleet telemetry and must only be used for demonstrations and automated
    tests, never presented as real measurements.
    """
    rows_per_vehicle = max(30, n_rows // n_vehicles)
    frames: list[pd.DataFrame] = []

    for vehicle_index in range(n_vehicles):
        rng = np.random.default_rng(random_seed + vehicle_index)
        vehicle_id = f"VEH-{vehicle_index:03d}"
        route_id = f"ROUTE-{vehicle_index % 3}"
        timestamps = _DEFAULT_BASE_TIME + pd.to_timedelta(np.arange(rows_per_vehicle), unit="min")
        hour = timestamps.hour + timestamps.minute / 60.0
        rush_hour = np.exp(-((hour - 8.5) ** 2) / 4.0) + np.exp(-((hour - 18.0) ** 2) / 4.0)

        occupancy = np.clip(10 + 45 * rush_hour + rng.normal(0, 4, rows_per_vehicle), 0, 60).round()
        boarding = np.clip(rng.poisson(2 + 6 * rush_hour), 0, None)
        co2 = 400 + 250 * rush_hour + 0.6 * occupancy + rng.normal(0, 15, rows_per_vehicle)
        pm25 = np.clip(8 + 20 * rush_hour + rng.normal(0, 3, rows_per_vehicle), 0, None)
        pm10 = np.clip(pm25 * 1.4 + rng.normal(0, 3, rows_per_vehicle), 0, None)
        temperature = 18 + 6 * np.sin((hour - 6) / 24 * 2 * np.pi) + rng.normal(0, 1, rows_per_vehicle)
        humidity = np.clip(50 + 10 * np.cos(hour / 24 * 2 * np.pi) + rng.normal(0, 5, rows_per_vehicle), 5, 95)
        stop_index = (np.arange(rows_per_vehicle) // 10) % 8
        stop_id = np.array([f"STOP-{s}" for s in stop_index])

        frames.append(
            pd.DataFrame(
                {
                    "eventTime": timestamps,
                    "vehicleId": vehicle_id,
                    "routeId": route_id,
                    "stopId": stop_id,
                    "co2": co2,
                    "pm25": pm25,
                    "pm10": pm10,
                    "temperature": temperature,
                    "humidity": humidity,
                    "occupancy": occupancy,
                    "boardingCount": boarding,
                }
            )
        )

    return pd.concat(frames, ignore_index=True)
