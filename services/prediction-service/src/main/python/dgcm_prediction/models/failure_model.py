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
    version = "v1.0.1"

    def predict(
        self,
        workload: WorkloadFeatureVector,
        gpu: GpuFeatureVector,
        history: HistoricalFeatureVector,
        memory_pred: GpuMemoryPrediction,
    ) -> FailurePrediction:
        _ = workload
        health_score = max(0.0, min(100.0, float(gpu.health_score)))
        ecc_errors = max(0, int(gpu.ecc_errors))
        thermal_stress = max(0.0, float(gpu.thermal_stress_ratio))
        oom_risk = max(0.0, min(1.0, float(memory_pred.oom_risk_score)))
        hist_fail = max(0.0, min(1.0, float(history.historical_failure_rate)))

        health_penalty = ((100.0 - health_score) / 100.0) * 0.45
        ecc_penalty = min(0.35, ecc_errors * 0.05)
        thermal_penalty = max(0.0, thermal_stress - 0.75) * 0.60
        mem_penalty = oom_risk * 0.35
        hist_penalty = hist_fail * 0.25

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