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


def _safe_float(
    value: Any,
    default: float,
    min_val: float | None = None,
    max_val: float | None = None,
) -> float:
    if value is None:
        result = default
    else:
        try:
            result = float(value)
            if result != result or result in (float("inf"), float("-inf")):
                result = default
        except (TypeError, ValueError):
            result = default
    if min_val is not None:
        result = max(min_val, result)
    if max_val is not None:
        result = min(max_val, result)
    return result


def _safe_int(
    value: Any,
    default: int,
    min_val: int | None = None,
    max_val: int | None = None,
) -> int:
    if value is None:
        result = default
    else:
        try:
            result = int(float(value))
        except (TypeError, ValueError):
            result = default
    if min_val is not None:
        result = max(min_val, result)
    if max_val is not None:
        result = min(max_val, result)
    return result


def extract_workload_features(payload: dict[str, Any] | None) -> WorkloadFeatureVector:
    data = payload if isinstance(payload, dict) else {}

    raw_id = data.get("workload_id")
    workload_id = (
        str(raw_id).strip()
        if raw_id is not None and str(raw_id).strip()
        else "unknown-workload"
    )

    raw_type = data.get("workload_type")
    workload_type = (
        str(raw_type).strip().upper()
        if raw_type is not None and str(raw_type).strip()
        else "TRAINING"
    )

    params_b = _safe_float(
        data.get("model_params_billions"), 7.0, min_val=0.01, max_val=10000.0
    )
    batch_size = _safe_int(data.get("batch_size"), 16, min_val=1, max_val=65536)
    seq_len = _safe_int(data.get("sequence_length"), 2048, min_val=1, max_val=2_097_152)
    gpu_count = _safe_int(data.get("gpu_count"), 1, min_val=1, max_val=16384)

    raw_precision = data.get("precision")
    precision = (
        str(raw_precision).strip().upper()
        if raw_precision is not None and str(raw_precision).strip()
        else "BF16"
    )

    raw_strategy = data.get("distributed_strategy")
    dist_strategy = (
        str(raw_strategy).strip().upper()
        if raw_strategy is not None and str(raw_strategy).strip()
        else "DDP"
    )

    max_steps = _safe_int(data.get("max_steps"), 1000, min_val=1, max_val=100_000_000)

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
        batch_size * seq_len * (params_b**0.5) * 0.45 * (bytes_per_param / 2.0)
    ) / max(1.0, gpu_count**0.5)

    optimizer_multiplier = (
        8.0
        if workload_type == "TRAINING" and precision in {"FP16", "BF16"}
        else (12.0 if workload_type == "TRAINING" else 0.0)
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
        model_params_billions=round(params_b, 4),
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