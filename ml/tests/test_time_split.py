"""Time-based split tests: chronological, deterministic, never random."""

from __future__ import annotations

import pandas as pd
import pytest

from app.features import builder


def _sample_frame(n: int) -> pd.DataFrame:
    return pd.DataFrame(
        {
            "eventTime": pd.date_range("2024-01-01", periods=n, freq="1min", tz="UTC"),
            "value": range(n),
        }
    )


def test_time_based_split_is_chronological() -> None:
    df = _sample_frame(100)
    train, test = builder.time_based_split(df, test_size=0.2)

    assert len(train) + len(test) == len(df)
    assert train["eventTime"].max() < test["eventTime"].min()


def test_time_based_split_is_deterministic_not_random() -> None:
    df = _sample_frame(50)
    train1, test1 = builder.time_based_split(df, test_size=0.3)
    train2, test2 = builder.time_based_split(df, test_size=0.3)

    pd.testing.assert_frame_equal(train1, train2)
    pd.testing.assert_frame_equal(test1, test2)


def test_time_based_split_respects_test_size_ratio_approximately() -> None:
    df = _sample_frame(200)
    train, test = builder.time_based_split(df, test_size=0.25)

    assert abs(len(test) / len(df) - 0.25) < 0.02


def test_time_based_split_does_not_reorder_or_shuffle_rows() -> None:
    shuffled = _sample_frame(60).sample(frac=1.0, random_state=99).reset_index(drop=True)
    train, test = builder.time_based_split(shuffled, test_size=0.2)

    assert train["value"].tolist() == sorted(train["value"].tolist())
    assert test["value"].tolist() == sorted(test["value"].tolist())
    assert max(train["value"]) < min(test["value"])


@pytest.mark.parametrize("bad_test_size", [0.0, 1.0, -0.1, 1.5])
def test_time_based_split_rejects_invalid_test_size(bad_test_size: float) -> None:
    df = _sample_frame(10)
    with pytest.raises(ValueError):
        builder.time_based_split(df, test_size=bad_test_size)
