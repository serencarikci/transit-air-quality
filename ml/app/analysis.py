"""Lightweight analysis helpers ported from Colab EDA / correlation notebooks."""

from __future__ import annotations

import pandas as pd


def min_max_normalize(df: pd.DataFrame) -> pd.DataFrame:
    """Scale each numeric column into [0, 1]; constant columns become 0.0."""
    result = df.copy()
    for column in result.columns:
        series = result[column]
        if not pd.api.types.is_numeric_dtype(series):
            continue
        min_value = float(series.min())
        max_value = float(series.max())
        result[column] = (
            0.0 if max_value == min_value else (series - min_value) / (max_value - min_value)
        )
    return result


def pearson_correlation_matrix(df: pd.DataFrame) -> pd.DataFrame:
    numeric = df.select_dtypes(include="number")
    if numeric.empty:
        raise ValueError("DataFrame has no numeric columns for correlation")
    return numeric.corr(method="pearson")


def merge_on_datetime(
    left: pd.DataFrame,
    right: pd.DataFrame,
    *,
    time_col: str = "date_time",
) -> pd.DataFrame:
    if time_col not in left.columns or time_col not in right.columns:
        raise ValueError(f"Both frames must contain '{time_col}'")
    left = left.copy()
    right = right.copy()
    left[time_col] = pd.to_datetime(left[time_col], utc=True)
    right[time_col] = pd.to_datetime(right[time_col], utc=True)
    return pd.merge(left, right, on=time_col, how="inner")
