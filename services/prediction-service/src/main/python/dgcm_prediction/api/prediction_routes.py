from __future__ import annotations

from typing import Any

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field, field_validator

from dgcm_prediction.api.health_routes import PREDICTION_REQUESTS_TOTAL
from dgcm_prediction.inference.batch_predictor import batch_predictor
from dgcm_prediction.inference.predictor import predictor

router = APIRouter(prefix="/api/v1/predictions", tags=["predictions"])


class PredictionRequest(BaseModel):
    workload_id: str = Field(..., min_length=1, max_length=128)
    workload_type: str = Field(default="TRAINING")
    model_params_billions: float = Field(default=7.0, gt=0.0, le=10000.0)
    batch_size: int = Field(default=16, ge=1, le=65536)
    sequence_length: int = Field(default=2048, ge=1, le=2_097_152)
    gpu_count: int = Field(default=1, ge=1, le=16384)
    precision: str = Field(default="BF16")
    distributed_strategy: str = Field(default="DDP")
    max_steps: int = Field(default=1000, ge=1, le=100_000_000)
    gpu_model: str = Field(default="H100-SXM5")
    gpu_memory_mb: float | None = Field(default=None, gt=0.0, le=1_048_576.0)
    temperature_celsius: float | None = Field(default=58.0, ge=0.0, le=130.0)
    power_utilization_ratio: float | None = Field(default=0.65, ge=0.0, le=1.25)
    ecc_errors: int | None = Field(default=0, ge=0, le=1_000_000)
    health_score: float | None = Field(default=98.0, ge=0.0, le=100.0)
    confidence_level: float = Field(default=0.90, gt=0.0, lt=1.0)
    historical_runs: list[dict[str, Any]] | None = Field(default_factory=list)
    telemetry: dict[str, Any] | None = Field(default=None)

    @field_validator("workload_id")
    @classmethod
    def validate_workload_id(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("workload_id must not be blank")
        return cleaned

    @field_validator("historical_runs", mode="before")
    @classmethod
    def normalize_historical_runs(cls, value: Any) -> list[dict[str, Any]]:
        if value is None:
            return []
        if not isinstance(value, list):
            raise ValueError("historical_runs must be a list")
        return [item for item in value if isinstance(item, dict)]


class BatchPredictionRequest(BaseModel):
    confidence_level: float = Field(default=0.90, gt=0.0, lt=1.0)
    items: list[PredictionRequest] = Field(min_length=1, max_length=256)


@router.post("/resource")
def predict_resource(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="resource").inc()
    try:
        payload = request.model_dump()
        res = predictor.predict(payload, confidence_level=request.confidence_level)
        return {
            "workload_id": res.workload_id,
            "gpu_model": res.gpu_model,
            "memory": res.memory,
            "confidence_interval": res.confidence_intervals["memory_mb"],
            "fallback_used": res.fallback_used,
        }
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc


@router.post("/duration")
def predict_duration(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="duration").inc()
    try:
        payload = request.model_dump()
        res = predictor.predict(payload, confidence_level=request.confidence_level)
        return {
            "workload_id": res.workload_id,
            "gpu_model": res.gpu_model,
            "duration": res.duration,
            "confidence_interval": res.confidence_intervals["duration_seconds"],
            "fallback_used": res.fallback_used,
        }
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc


@router.post("/failure")
def predict_failure(request: PredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="failure").inc()
    try:
        payload = request.model_dump()
        res = predictor.predict(payload, confidence_level=request.confidence_level)
        return {
            "workload_id": res.workload_id,
            "gpu_model": res.gpu_model,
            "failure": res.failure,
            "oom_risk_score": res.memory["oom_risk_score"],
            "fallback_used": res.fallback_used,
        }
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc


@router.post("/batch")
def predict_batch(request: BatchPredictionRequest) -> dict[str, Any]:
    PREDICTION_REQUESTS_TOTAL.labels(endpoint="batch").inc()
    try:
        raw_items = [item.model_dump() for item in request.items]
        predictions = batch_predictor.predict_batch(
            raw_items, confidence_level=request.confidence_level
        )
        return {"predictions": predictions, "count": len(predictions)}
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc