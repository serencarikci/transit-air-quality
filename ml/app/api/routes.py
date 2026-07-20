"""HTTP routes for the ml-service.

Endpoints:
- GET  /health
- POST /api/v1/training-jobs
- GET  /api/v1/training-jobs/{jobId}
- GET  /api/v1/models
- POST /api/v1/models/{modelId}/predict
- POST /api/v1/models/{modelId}/activate
"""

from __future__ import annotations

from fastapi import APIRouter, Depends, HTTPException, Query, Request, status

from app.core.config import Settings
from app.models.schemas import (
    HealthResponse,
    ModelListResponse,
    ModelSummary,
    PredictionResponse,
    PredictionType,
    PredictRequest,
    TrainingJobRequest,
    TrainingJobResponse,
)
from app.services.prediction import (
    InvalidPredictionRequestError,
    ModelNotPredictableError,
    PredictionService,
)
from app.services.registry import ModelNotFoundError, ModelRegistry
from app.services.training import TrainingJobNotFoundError, TrainingService

router = APIRouter()


def get_settings_dep(request: Request) -> Settings:
    return request.app.state.settings  # type: ignore[no-any-return]


def get_registry(request: Request) -> ModelRegistry:
    return request.app.state.registry  # type: ignore[no-any-return]


def get_training_service(request: Request) -> TrainingService:
    return request.app.state.training_service  # type: ignore[no-any-return]


def get_prediction_service(request: Request) -> PredictionService:
    return request.app.state.prediction_service  # type: ignore[no-any-return]


@router.get("/health", response_model=HealthResponse, tags=["health"])
def health(settings: Settings = Depends(get_settings_dep)) -> HealthResponse:
    return HealthResponse(service=settings.app_name, version=settings.app_version)


@router.post(
    "/api/v1/training-jobs",
    response_model=TrainingJobResponse,
    status_code=status.HTTP_201_CREATED,
    tags=["training"],
)
def create_training_job(
    payload: TrainingJobRequest,
    service: TrainingService = Depends(get_training_service),
) -> TrainingJobResponse:
    return service.submit(payload)


@router.get(
    "/api/v1/training-jobs/{job_id}",
    response_model=TrainingJobResponse,
    tags=["training"],
)
def get_training_job(
    job_id: str,
    service: TrainingService = Depends(get_training_service),
) -> TrainingJobResponse:
    try:
        return service.get(job_id)
    except TrainingJobNotFoundError as exc:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND, detail=f"Training job '{job_id}' not found"
        ) from exc


@router.get("/api/v1/models", response_model=ModelListResponse, tags=["models"])
def list_models(
    prediction_type: PredictionType | None = Query(default=None, alias="predictionType"),
    registry: ModelRegistry = Depends(get_registry),
) -> ModelListResponse:
    return ModelListResponse(models=registry.list_models(prediction_type))


@router.post(
    "/api/v1/models/{model_id}/predict",
    response_model=PredictionResponse,
    tags=["models"],
)
def predict(
    model_id: str,
    payload: PredictRequest,
    service: PredictionService = Depends(get_prediction_service),
) -> PredictionResponse:
    try:
        return service.predict(model_id, payload)
    except ModelNotFoundError as exc:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND, detail=f"Model '{model_id}' not found"
        ) from exc
    except (InvalidPredictionRequestError, ModelNotPredictableError) as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc)) from exc


@router.post(
    "/api/v1/models/{model_id}/activate",
    response_model=ModelSummary,
    tags=["models"],
)
def activate_model(
    model_id: str,
    registry: ModelRegistry = Depends(get_registry),
) -> ModelSummary:
    try:
        return registry.activate(model_id)
    except ModelNotFoundError as exc:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND, detail=f"Model '{model_id}' not found"
        ) from exc
