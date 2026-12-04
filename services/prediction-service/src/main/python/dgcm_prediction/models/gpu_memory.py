from __future__ import annotations

from dataclasses import dataclass

from dgcm_prediction.features.gpu_features import GpuFeatureVector
from dgcm_prediction.features.historical_features import HistoricalFeatureVector
from dgcm_prediction.features.workload_features import WorkloadFeatureVector


@dataclass(frozen=True)
class GpuMemoryPrediction:
    predicted_peak_memory_mb: float
    recommended_memory_mb: float
    per_gpu_vram_mb: float
    oom_risk_score: float
    fits_node_vram: bool


class GpuMemoryModel:
    model_name = "gpu-memory"
    version = "v1.0.0"

    def __init__(self, safety_headroom: float = 1.15) -> None:
        self.safety_headroom = max(1.0, float(safety_headroom))

    def predict(
        self,
        workload: WorkloadFeatureVector,
        gpu: GpuFeatureVector,
        history: HistoricalFeatureVector,
    ) -> GpuMemoryPrediction:
        analytical_peak = (
            workload.parameter_memory_mb
            + workload.activation_memory_mb
            + workload.optimizer_memory_mb
        ) * 1.08

        if history.sample_count > 0 and history.avg_peak_memory_mb > 0:
            peak_mb = round((0.65 * analytical_peak) + (0.35 * history.avg_peak_memory_mb), 2)
        else:
            peak_mb = round(analytical_peak, 2)

        recommended_mb = round(peak_mb * self.safety_headroom, 2)
        ratio = recommended_mb / max(1.0, gpu.vram_mb)
        oom_risk = round(min(0.99, max(0.01, (ratio ** 2) * 0.45 + history.historical_failure_rate * 0.25)), 4)
        fits = recommended_mb <= gpu.vram_mb

        return GpuMemoryPrediction(
            predicted_peak_memory_mb=peak_mb,
            recommended_memory_mb=recommended_mb,
            per_gpu_vram_mb=gpu.vram_mb,
            oom_risk_score=oom_risk,
            fits_node_vram=fits,
        )