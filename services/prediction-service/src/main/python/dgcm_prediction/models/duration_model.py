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
    version = "v1.0.1"

    def predict(
        self,
        workload: WorkloadFeatureVector,
        gpu: GpuFeatureVector,
        history: HistoricalFeatureVector,
    ) -> DurationPrediction:
        params_b = max(0.01, float(workload.model_params_billions))
        batch_size = max(1, int(workload.batch_size))
        seq_len = max(1, int(workload.sequence_length))
        gpu_count = max(1, int(workload.gpu_count))
        max_steps = max(1, int(workload.max_steps))
        fp16_tflops = max(10.0, float(gpu.fp16_tflops))

        tokens_per_step = batch_size * seq_len
        tflops_per_step = (6.0 * params_b * 1e9 * tokens_per_step) / 1e12

        cluster_tflops = max(1.0, fp16_tflops * gpu_count * 0.42)
        scaling_efficiency = (
            1.0
            if gpu_count == 1
            else max(0.55, 1.0 - (0.04 * (gpu_count - 1)))
        )
        effective_tflops = max(0.1, cluster_tflops * scaling_efficiency)

        step_seconds = max(0.001, tflops_per_step / effective_tflops)
        if history.avg_step_time_ms > 0.0:
            step_seconds = (0.6 * step_seconds) + (
                0.4 * (float(history.avg_step_time_ms) / 1000.0)
            )

        analytical_total_sec = step_seconds * max_steps
        if history.sample_count > 0 and history.avg_duration_seconds > 0.0:
            total_sec = (0.65 * analytical_total_sec) + (
                0.35 * float(history.avg_duration_seconds)
            )
        else:
            total_sec = analytical_total_sec

        duration_sec = round(max(1.0, total_sec), 2)
        step_ms = round((duration_sec / max_steps) * 1000.0, 2)
        throughput = round((batch_size * max_steps) / max(0.01, duration_sec), 2)

        return DurationPrediction(
            predicted_duration_seconds=duration_sec,
            estimated_step_time_ms=step_ms,
            throughput_samples_per_sec=throughput,
        )