from __future__ import annotations

from dataclasses import dataclass

from dgcm_prediction.features.gpu_features import GpuFeatureVector
from dgcm_prediction.features.historical_features import HistoricalFeatureVector
from dgcm_prediction.features.workload_features import WorkloadFeatureVector


@dataclass(frozen=True)
class DurationPrediction:
    predicted_duration_seconds: float
    estimated_step_time_ms: float
    throughput_samples_per_sec: float


class DurationModel:
    model_name = "job-duration"
    version = "v1.0.0"

    def predict(
        self,
        workload: WorkloadFeatureVector,
        gpu: GpuFeatureVector,
        history: HistoricalFeatureVector,
    ) -> DurationPrediction:
        # Total FLOPs proxy (in TFLOPs) across all steps
        tokens_per_step = workload.batch_size * workload.sequence_length
        tflops_per_step = (6.0 * workload.model_params_billions * 1e9 * tokens_per_step) / 1e12

        cluster_tflops = max(1.0, gpu.fp16_tflops * workload.gpu_count * 0.42)
        scaling_efficiency = 1.0 if workload.gpu_count == 1 else max(0.55, 1.0 - (0.04 * (workload.gpu_count - 1)))
        effective_tflops = max(0.1, cluster_tflops * scaling_efficiency)

        step_seconds = tflops_per_step / effective_tflops
        if history.avg_step_time_ms > 0:
            step_seconds = (0.6 * step_seconds) + (0.4 * (history.avg_step_time_ms / 1000.0))

        analytical_total_sec = step_seconds * workload.max_steps
        if history.sample_count > 0 and history.avg_duration_seconds > 0:
            total_sec = (0.65 * analytical_total_sec) + (0.35 * history.avg_duration_seconds)
        else:
            total_sec = analytical_total_sec

        duration_sec = round(max(1.0, total_sec), 2)
        step_ms = round((duration_sec / max(1, workload.max_steps)) * 1000.0, 2)
        throughput = round((workload.batch_size * workload.max_steps) / duration_sec, 2)

        return DurationPrediction(
            predicted_duration_seconds=duration_sec,
            estimated_step_time_ms=step_ms,
            throughput_samples_per_sec=throughput,
        )