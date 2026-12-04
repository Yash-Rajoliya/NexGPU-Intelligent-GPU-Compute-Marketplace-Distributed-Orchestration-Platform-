from __future__ import annotations

from dataclasses import dataclass

from dgcm_prediction.features.gpu_features import GpuFeatureVector
from dgcm_prediction.features.historical_features import HistoricalFeatureVector
from dgcm_prediction.features.workload_features import WorkloadFeatureVector
from dgcm_prediction.models.gpu_memory_model import GpuMemoryPrediction


@dataclass(frozen=True)
class FailurePrediction:
    failure_probability: float
    risk_level: str
    primary_risk_factor: str
    recommended_checkpoint_interval_sec: int


class FailureModel:
    model_name = "gpu-failure"
    version = "v1.0.0"

    def predict(
        self,
        workload: WorkloadFeatureVector,
        gpu: GpuFeatureVector,
        history: HistoricalFeatureVector,
        memory_pred: GpuMemoryPrediction,
    ) -> FailurePrediction:
        health_penalty = max(0.0, (100.0 - gpu.health_score) / 100.0) * 0.45
        ecc_penalty = min(0.35, gpu.ecc_errors * 0.05)
        thermal_penalty = max(0.0, gpu.thermal_stress_ratio - 0.75) * 0.60
        mem_penalty = memory_pred.oom_risk_score * 0.35
        hist_penalty = history.historical_failure_rate * 0.25

        factors = {
            "HARDWARE_HEALTH": health_penalty,
            "ECC_ERRORS": ecc_penalty,
            "THERMAL_THROTTLING": thermal_penalty,
            "GPU_MEMORY_PRESSURE": mem_penalty,
            "HISTORICAL_FAILURES": hist_penalty,
        }
        top_factor = max(factors, key=lambda k: factors[k])

        prob = round(
            min(0.99, max(0.01, 0.02 + sum(factors.values()))),
            4,
        )

        if prob >= 0.65:
            risk_level = "HIGH"
            ckpt_interval = 120
        elif prob >= 0.30:
            risk_level = "MEDIUM"
            ckpt_interval = 300
        else:
            risk_level = "LOW"
            ckpt_interval = 900

        return FailurePrediction(
            failure_probability=prob,
            risk_level=risk_level,
            primary_risk_factor=top_factor,
            recommended_checkpoint_interval_sec=ckpt_interval,
        )