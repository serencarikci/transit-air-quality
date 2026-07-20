"""Indoor sensor feature contract from Colab AirQualityPredictionModel.

Features used to predict `air_quality`:
co2, gas_resistance, humidity, pressure, temperature.
"""

from __future__ import annotations

import numpy as np
import pandas as pd

INDOOR_FEATURE_COLUMNS: list[str] = [
    "co2",
    "gasResistance",
    "humidity",
    "pressure",
    "temperature",
]

INDOOR_TARGET_COLUMN = "airQuality"

_RAW_RENAME = {
    "gas_resistance": "gasResistance",
    "air_quality": "airQuality",
}

_RAW_REQUIRED = ["date_time", "co2", "gas_resistance", "humidity", "pressure", "temperature"]


def build_indoor_feature_frame(raw: pd.DataFrame) -> pd.DataFrame:
    """Normalize Colab indoor CSV columns into the model feature contract."""
    missing = [c for c in _RAW_REQUIRED if c not in raw.columns]
    if missing:
        raise ValueError(f"Indoor dataset is missing required columns: {missing}")

    df = raw.copy()
    df["date_time"] = pd.to_datetime(df["date_time"], utc=True)
    df = df.rename(columns=_RAW_RENAME)
    for column in INDOOR_FEATURE_COLUMNS:
        df[column] = df[column].astype(float)
    if "airQuality" in df.columns:
        df["airQuality"] = df["airQuality"].astype(float)
    return df.sort_values("date_time").reset_index(drop=True)


def generate_indoor_synthetic_dataset(
    *,
    n_rows: int = 2000,
    random_seed: int = 42,
) -> pd.DataFrame:
    """Synthetic indoor IoT metrics matching Colab `in_door_metrics_kva.csv` schema.

    Clearly fabricated — for demos/tests only, not real fleet telemetry.
    """
    rng = np.random.default_rng(random_seed)
    timestamps = pd.Timestamp("2022-08-10T09:44:39Z") + pd.to_timedelta(
        np.arange(n_rows) * 10, unit="s"
    )
    hour = timestamps.hour + timestamps.minute / 60.0
    load = np.exp(-((hour - 8.5) ** 2) / 4.0) + np.exp(-((hour - 18.0) ** 2) / 4.0)

    co2 = 400 + 350 * load + rng.normal(0, 25, n_rows)
    humidity = np.clip(35 + 8 * load + rng.normal(0, 3, n_rows), 20, 60)
    temperature = 28 + 6 * load + rng.normal(0, 1.5, n_rows)
    pressure = 909 + rng.normal(0, 3, n_rows)
    gas_resistance = 530_000 - 40_000 * load + rng.normal(0, 15_000, n_rows)
    # Higher air_quality is better in the Colab notebooks (~60–100).
    air_quality = np.clip(
        100 - 0.02 * (co2 - 400) - 0.05 * np.maximum(0, humidity - 40) + rng.normal(0, 1.5, n_rows),
        60,
        100,
    )

    return pd.DataFrame(
        {
            "date_time": timestamps,
            "air_quality": air_quality,
            "co2": co2,
            "gas_resistance": gas_resistance,
            "humidity": humidity,
            "pressure": pressure,
            "temperature": temperature,
        }
    )
