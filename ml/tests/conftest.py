"""Shared pytest fixtures: an isolated app/settings per test using tmp_path."""

from __future__ import annotations

from collections.abc import Iterator

import pytest
from fastapi.testclient import TestClient

from app.core.config import Settings
from app.main import create_app


@pytest.fixture
def settings(tmp_path) -> Settings:
    return Settings(
        model_registry_dir=str(tmp_path / "model_registry"),
        mlflow_tracking_uri=str(tmp_path / "mlruns"),
        default_synthetic_rows=300,
    )


@pytest.fixture
def client(settings: Settings) -> Iterator[TestClient]:
    application = create_app(settings)
    with TestClient(application) as test_client:
        yield test_client
