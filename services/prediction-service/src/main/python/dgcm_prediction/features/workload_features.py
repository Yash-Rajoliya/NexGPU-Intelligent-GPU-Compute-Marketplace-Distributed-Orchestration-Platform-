from __future__ import annotations

from dataclasses import dataclass
from typing import Any


@dataclass(frozen=True)
class WorkloadFeatureVector:
    workload_id: str
    workload_type: str
    model_params_billions: float
    batch_size: int
    sequence_length: int
    gpu_count: int
    precision: str
    distributed_strategy: str
    max_steps: int
    parameter_memory_mb: float
    activation_memory_mb: float
    optimizer_memory_mb: float
    compute_intensity_score: float


def extract_workload_features(payload: dict[str, Any]) -> WorkloadFeatureVector:
    workload_id = str(payload.get("workload_id", "unknown-workload"))
    workload_type = str(payload.get("workload_type", "TRAINING")).upper()
    params_b = max(0.01, float(payload.get("model_params_billions", 7.0)))
    batch_size = max(1, int(payload.get("batch_size", 16)))
    seq_len = max(64, int(payload.get("sequence_length", 2048)))
    gpu_count = max(1, int(payload.get("gpu_count", 1)))
    precision = str(payload.get("precision", "BF16")).upper()
    dist_strategy = str(payload.get("distributed_strategy", "DDP")).upper()
    max_steps = max(1, int(payload.get("max_steps", 1000)))

    bytes_per_param = {
        "FP32": 4.0,
        "TF32": 4.0,
        "FP16": 2.0,
        "BF16": 2.0,
        "FP8": 1.0,
        "INT8": 1.0,
        "INT4": 0.5,
    }.get(precision, 2.0)

    param_mem_mb = (params_b * 1e9 * bytes_per_param) / (1024.0 * 1024.0)
    if dist_strategy in {"FSDP", "DEEPSPEED_Z3", "TP"}:
        param_mem_mb /= gpu_count

    activation_mem_mb = (
        batch_size * seq_len * (params_b ** 0.5) * 0.45 * (bytes_per_param / 2.0)
    ) / max(1.0, gpu_count ** 0.5)

    optimizer_multiplier = 8.0 if workload_type == "TRAINING" and precision in {"FP16", "BF16"} else (
        12.0 if workload_type == "TRAINING" else 0.0
    )
    optimizer_mem_mb = param_mem_mb * optimizer_multiplier
    if dist_strategy in {"FSDP", "DEEPSPEED_Z3"} and optimizer_mem_mb > 0:
        optimizer_mem_mb /= gpu_count

    compute_intensity = min(
        10.0,
        round((params_b * 0.35) + (batch_size * seq_len / 16384.0), 4),
    )

    return WorkloadFeatureVector(
        workload_id=workload_id,
        workload_type=workload_type,
        model_params_billions=params_b,
        batch_size=batch_size,
        sequence_length=seq_len,
        gpu_count=gpu_count,
        precision=precision,
        distributed_strategy=dist_strategy,
        max_steps=max_steps,
        parameter_memory_mb=round(param_mem_mb, 2),
        activation_memory_mb=round(activation_mem_mb, 2),
        optimizer_memory_mb=round(optimizer_mem_mb, 2),
        compute_intensity_score=compute_intensity,
    )