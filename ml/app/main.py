"""FastAPI application factory and entrypoint for the ml-service.

Run locally with:

    uvicorn app.main:app --host 0.0.0.0 --port 8090
"""

from __future__ import annotations

import mlflow
from fastapi import FastAPI

from app.api.routes import router
from app.core.config import Settings, get_settings
from app.services.prediction import PredictionService
from app.services.registry import ModelRegistry
from app.services.training import TrainingService


def create_app(settings: Settings | None = None) -> FastAPI:
    """Build a fully wired FastAPI app.

    Accepting an explicit `settings` instance (rather than only reading the
    process-wide cached settings) lets tests construct isolated app instances
    that each point at their own temporary MLflow/model-registry directories.
    """
    resolved_settings = settings or get_settings()
    mlflow.set_tracking_uri(resolved_settings.mlflow_tracking_uri)

    registry = ModelRegistry(resolved_settings)
    training_service = TrainingService(settings=resolved_settings, registry=registry)
    prediction_service = PredictionService(registry=registry)

    application = FastAPI(
        title=resolved_settings.app_name,
        version=resolved_settings.app_version,
        description="TransitAirQuality ML service: training, model registry, and inference.",
    )
    application.state.settings = resolved_settings
    application.state.registry = registry
    application.state.training_service = training_service
    application.state.prediction_service = prediction_service
    application.include_router(router)
    return application


app = create_app()
