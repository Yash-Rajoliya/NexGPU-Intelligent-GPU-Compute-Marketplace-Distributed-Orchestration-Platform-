
"""Liveness, readiness and Prometheus metrics endpoints."""

from fastapi import APIRouter, Response
from prometheus_client import CONTENT_TYPE_LATEST, generate_latest

from config import get_settings
from models.model_registry import registry

router = APIRouter()


@router.get("/live")
def liveness() -> dict[str, str]:
    """Liveness should not depend on databases or remote services."""
    return {"status": "alive"}


@router.get("/ready")
def readiness() -> Response:
    settings = get_settings()
    missing_models = [
        name
        for name in (
            "workload-duration",
            "gpu-memory",
            "capacity-demand",
            "market-price",
        )
        if not registry.contains(name)
    ]

    if missing_models:
        return Response(
            content='{"status":"not_ready","missing_models":['
            + ",".join(f'"{name}"' for name in missing_models)
            + "]}",
            status_code=503,
            media_type="application/json",
        )

    # The local path is informational here: models are currently initialized
    # in-process. Persistent model-store availability is checked separately
    # when a persistent model-loading implementation is enabled.
    return Response(
        content='{"status":"ready"}',
        status_code=200,
        media_type="application/json",
    )


@router.get("/metrics")
def metrics() -> Response:
    return Response(
        content=generate_latest(),
        media_type=CONTENT_TYPE_LATEST,
    )
