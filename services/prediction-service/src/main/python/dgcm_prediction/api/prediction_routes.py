from __future__ import annotations

from typing import Any

from fastapi import APIRouter
from pydantic import BaseModel, Field

from dgcm_prediction.api.health_routes import PREDICTION_REQUESTS_TOTAL
from dgcm_prediction.inference.batch_predictor import batch_predictor
from dgcm_prediction.inference.predictor import predictor

router = APIRouter(prefix="/api/v1/predictions", tags=["predictions"])


class PredictionRequest(BaseModel):
    workload_id: str = Field(..., min_length=1)
    workload_type: str = Field(default="TRAINING")
    model_params_billions: float = Field(default=7.0, gt=0)
    batch_size: int = Field(default=16, ge=1)
    sequence_length: int = Field(default=2048, ge=1)
    gpu_count: int = Field(default=1, ge=1)
    precision: str = Field(default="BF16")
    distributed_strategy: str = Field(default="DDP")
    max_steps: int = Field(default=1000, ge=1)
    gpu_model: str = Field(default="H100-SXM5")
    gpu_memory_mb: float | None = Field(default=None, gt=0)
    temperature_celsius: float = Field(default=58.0)
    power_utilization_ratio: float = Field(default=0.65)
    ecc_errors: int = Field(default=0, ge=0)
    health_score: float = Field(default=98.0, ge=0, le=100)
    confidence_level: float = Field(default=0.90, gt=0.0, lt=1.0)
    historical_runs: list[dict[str, Any]] = Field(default_factory=list)


class BatchPredictionRequest(BaseModel):
    confidence_level: float = Field(default=0.90, gt=0.0, lt=1.0)
    items: list[PredictionRequest] = Field(min_length=1)


@router.post("/resource")
def predict_resource(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="resource").inc()
    payload = request.model_dump()
    res = predictor.predict(payload, confidence_level=request.confidence_level)
    return {
        "workload_id": res.workload_id,
        "gpu_model": res.gpu_model,
        "memory": res.memory,
        "confidence_interval": res.confidence_intervals["memory_mb"],
    }


@router.post("/duration")
def predict_duration(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="duration").inc()
    payload = request.model_dump()
    res = predictor.predict(payload, confidence_level=request.confidence_level)
    return {
        "workload_id": res.workload_id,
        "gpu_model": res.gpu_model,
        "duration": res.duration,
        "confidence_interval": res.confidence_intervals["duration_seconds"],
    }


@router.post("/failure")
def predict_failure(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="failure").inc()
    payload = request.model_dump()
    res = predictor.predict(payload, confidence_level=request.confidence_level)
    return {
        "workload_id": res.workload_id,
        "gpu_model": res.gpu_model,
        "failure": res.failure,
        "oom_risk_score": res.memory["oom_risk_score"],
    }


@router.post("/batch")
def predict_batch(request: BatchPredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="batch").inc()
    raw_items = [item.model_dump() for item in request.items]
    predictions = batch_predictor.predict_batch(raw_items, confidence_level=request.confidence_level)
    return {"predictions": predictions, "count": len(predictions)}