
"""Prediction REST endpoints."""

from time import perf_counter
from typing import Any, Literal

from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, ConfigDict, Field, field_validator

from pipelines.inference_pipeline import run_prediction
from utils.logging import get_logger
from utils.metrics import record_prediction

router = APIRouter()
logger = get_logger(__name__)


class PredictionRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    prediction_type: Literal[
        "workload_duration",
        "gpu_memory",
        "capacity_demand",
        "market_price",
    ]
    features: dict[str, Any] = Field(min_length=1)

    @field_validator("features")
    @classmethod
    def validate_features(cls, value: dict[str, Any]) -> dict[str, Any]:
        if len(value) > 100:
            raise ValueError("At most 100 feature fields are allowed")
        return value


class PredictionResponse(BaseModel):
    prediction_type: str
    prediction: float
    unit: str
    model_name: str
    interval: dict[str, float] | None = None
    comparable_observations: int | None = None
    features: dict[str, Any]


@router.post("", response_model=PredictionResponse)
def predict(body: PredictionRequest, request: Request) -> dict[str, Any]:
    started = perf_counter()
    status = "success"

    try:
        result = run_prediction(body.prediction_type, body.features)
        record_prediction(
            prediction_type=body.prediction_type,
            status=status,
            duration_seconds=perf_counter() - started,
        )
        return result
    except (ValueError, KeyError, TypeError) as exc:
        status = "invalid_input"
        logger.warning(
            "prediction_rejected",
            extra={
                "prediction_type": body.prediction_type,
                "reason": str(exc),
                "correlation_id": request.headers.get("X-Correlation-ID"),
            },
        )
        record_prediction(
            prediction_type=body.prediction_type,
            status=status,
            duration_seconds=perf_counter() - started,
        )
        raise HTTPException(status_code=422, detail=str(exc)) from exc
    except Exception as exc:
        logger.exception(
            "prediction_failed",
            extra={"prediction_type": body.prediction_type},
        )
        record_prediction(
            prediction_type=body.prediction_type,
            status="error",
            duration_seconds=perf_counter() - started,
        )
        raise HTTPException(
            status_code=500,
            detail="Prediction failed",
        ) from exc
