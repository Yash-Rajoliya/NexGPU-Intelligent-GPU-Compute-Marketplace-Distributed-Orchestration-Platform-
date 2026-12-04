from __future__ import annotations

from dataclasses import asdict, dataclass
from typing import Any

from dgcm_prediction.config.settings import settings
from dgcm_prediction.features.gpu_features import extract_gpu_features
from dgcm_prediction.features.historical_features import extract_historical_features
from dgcm_prediction.features.workload_features import extract_workload_features
from dgcm_prediction.inference.confidence import compute_confidence_interval
from dgcm_prediction.models.model_registry import ModelRegistry, model_registry


@dataclass(frozen=True)
class PredictionResponse:
    workload_id: str
    gpu_model: str
    memory: dict[str, Any]
    duration: dict[str, Any]
    failure: dict[str, Any]
    confidence_intervals: dict[str, Any]


class WorkloadPredictor:
    def __init__(self, registry: ModelRegistry = model_registry) -> None:
        self.registry = registry

    def predict(self, payload: dict[str, Any], confidence_level: float | None = None) -> PredictionResponse:
        cl = confidence_level if confidence_level is not None else settings.default_confidence_level

        workload_vec = extract_workload_features(payload)
        gpu_vec = extract_gpu_features(payload)
        hist_vec = extract_historical_features(payload)

        mem_pred = self.registry.gpu_memory_model.predict(workload_vec, gpu_vec, hist_vec)
        dur_pred = self.registry.duration_model.predict(workload_vec, gpu_vec, hist_vec)
        fail_pred = self.registry.failure_model.predict(workload_vec, gpu_vec, hist_vec, mem_pred)

        mem_ci = compute_confidence_interval(
            mem_pred.recommended_memory_mb,
            confidence_level=cl,
            relative_spread=0.12,
            historical_samples=hist_vec.sample_count,
        )
        dur_ci = compute_confidence_interval(
            dur_pred.predicted_duration_seconds,
            confidence_level=cl,
            relative_spread=0.18,
            historical_samples=hist_vec.sample_count,
        )

        return PredictionResponse(
            workload_id=workload_vec.workload_id,
            gpu_model=gpu_vec.gpu_model,
            memory=asdict(mem_pred),
            duration=asdict(dur_pred),
            failure=asdict(fail_pred),
            confidence_intervals={
                "memory_mb": asdict(mem_ci),
                "duration_seconds": asdict(dur_ci),
            },
        )


predictor = WorkloadPredictor()