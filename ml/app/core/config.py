"""Runtime configuration for the ml-service, overridable via environment variables."""

from __future__ import annotations

from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Application settings.

    All values can be overridden with `ML_SERVICE_<FIELD_NAME>` environment
    variables (e.g. `ML_SERVICE_PORT=9000`) or a local `.env` file.
    """

    model_config = SettingsConfigDict(env_prefix="ML_SERVICE_", env_file=".env", extra="ignore")

    app_name: str = "transitairquality-ml-service"
    app_version: str = "0.6.0"
    host: str = "0.0.0.0"
    port: int = 8090

    random_seed: int = 42
    default_test_size: float = 0.2
    default_synthetic_rows: int = 2000

    mlflow_tracking_uri: str = "./mlruns"
    mlflow_experiment_name: str = "transitairquality-ml-service"
    model_registry_dir: str = "./model_registry"


@lru_cache
def get_settings() -> Settings:
    """Return the process-wide default settings instance (cached)."""
    return Settings()
