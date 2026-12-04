from __future__ import annotations

import logging
from dataclasses import asdict, dataclass
from typing import Any

from dgcm_prediction.config.settings import settings
from dgcm_prediction.features.gpu_features import extract_gpu_features
from dgcm_prediction.features.historical_features import extract_historical_features
from dgcm_prediction.features.workload_features import extract_workload_features
from dgcm_prediction.inference.confidence import compute_confidence_interval
from dgcm_prediction.models.model_registry import ModelRegistry, model_registry

logger = logging.getLogger(__name__)


@dataclass(frozen=True)
class PredictionResponse:
    workload_id: str
    gpu_model: str
    memory: dict[str, Any]
    duration: dict[str, Any]
    failure: dict[str, Any]
    confidence_intervals: dict[str, Any]
    fallback_used: bool = False


class WorkloadPredictor:
    def __init__(self, registry: ModelRegistry = model_registry) -> None:
        self.registry = registry

    def predict(
        self,
        payload: dict[str, Any] | None,
        confidence_level: float | None = None,
    ) -> PredictionResponse:
        safe_payload = payload if isinstance(payload, dict) else {}
        cl = (
            confidence_level
            if confidence_level is not None
            else settings.default_confidence_level
        )

        workload_vec = extract_workload_features(safe_payload)
        gpu_vec = extract_gpu_features(safe_payload)
        hist_vec = extract_historical_features(safe_payload)

        fallback_used = False
        try:
            mem_pred = self.registry.gpu_memory_model.predict(
                workload_vec, gpu_vec, hist_vec
            )
            dur_pred = self.registry.duration_model.predict(
                workload_vec, gpu_vec, hist_vec
            )
            fail_pred = self.registry.failure_model.predict(
                workload_vec, gpu_vec, hist_vec, mem_pred
            )
            mem_dict = asdict(mem_pred)
            dur_dict = asdict(dur_pred)
            fail_dict = asdict(fail_pred)
            rec_mem_mb = mem_pred.recommended_memory_mb
            pred_dur_sec = dur_pred.predicted_duration_seconds
        except Exception as exc:
            logger.warning(
                "Primary inference failed for workload=%s, using safe fallback: %s",
                workload_vec.workload_id,
                exc,
            )
            fallback_used = True
            est_mem = max(1024.0, round(workload_vec.parameter_memory_mb * 1.25, 2))
            est_dur = max(1.0, round(float(workload_vec.max_steps) * 0.5, 2))
            mem_dict = {
                "predicted_peak_memory_mb": round(est_mem / 1.15, 2),
                "recommended_memory_mb": est_mem,
                "per_gpu_vram_mb": gpu_vec.vram_mb,
                "oom_risk_score": 0.15,
                "fits_node_vram": est_mem <= gpu_vec.vram_mb,
            }
            dur_dict = {
                "predicted_duration_seconds": est_dur,
                "estimated_step_time_ms": round(
                    (est_dur / max(1, workload_vec.max_steps)) * 1000.0, 2
                ),
                "throughput_samples_per_sec": round(
                    (workload_vec.batch_size * workload_vec.max_steps) / est_dur, 2
                ),
            }
            fail_dict = {
                "failure_probability": 0.10,
                "risk_level": "LOW",
                "primary_risk_factor": "FALLBACK_BASELINE",
                "recommended_checkpoint_interval_sec": 300,
            }
            rec_mem_mb = est_mem
            pred_dur_sec = est_dur

        mem_ci = compute_confidence_interval(
            rec_mem_mb,
            confidence_level=cl,
            relative_spread=0.12,
            historical_samples=hist_vec.sample_count,
        )
        dur_ci = compute_confidence_interval(
            pred_dur_sec,
            confidence_level=cl,
            relative_spread=0.18,
            historical_samples=hist_vec.sample_count,
        )

        return PredictionResponse(
            workload_id=workload_vec.workload_id,
            gpu_model=gpu_vec.gpu_model,
            memory=mem_dict,
            duration=dur_dict,
            failure=fail_dict,
            confidence_intervals={
                "memory_mb": asdict(mem_ci),
                "duration_seconds": asdict(dur_ci),
            },
            fallback_used=fallback_used,
        )


predictor = WorkloadPredictor()