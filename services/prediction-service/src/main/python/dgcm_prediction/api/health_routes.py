from __future__ import annotations

from fastapi import APIRouter
from prometheus_client import CONTENT_TYPE_LATEST, Counter, generate_latest
from starlette.responses import Response

from dgcm_prediction.config.settings import settings
from dgcm_prediction.models.model_registry import model_registry

router = APIRouter(tags=["health"])

PREDICTION_REQUESTS_TOTAL = Counter(
    "dgcm_prediction_requests_total",
    "Total prediction requests served by dgcm-prediction-service",
    ["endpoint"],
)


@router.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP", "service": settings.service_name}


@router.get("/api/v1/predictions/models")
def list_models() -> dict[str, object]:
    models = model_registry.list_models()
    return {"models": models, "count": len(models)}


@router.get("/metrics")
def metrics() -> Response:
    return Response(content=generate_latest(), media_type=CONTENT_TYPE_LATEST)