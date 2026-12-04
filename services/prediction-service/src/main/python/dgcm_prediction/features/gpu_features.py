from __future__ import annotations

from dataclasses import dataclass
from typing import Any


_GPU_SPECS: dict[str, tuple[float, float, float, float]] = {
    # model: (vram_mb, fp16_tflops, mem_bandwidth_gbps, thermal_cap_c)
    "H100-SXM5": (81920.0, 989.0, 3350.0, 83.0),
    "H100-PCIE": (81920.0, 756.0, 2000.0, 83.0),
    "H200-SXM5": (144384.0, 989.0, 4800.0, 83.0),
    "A100-80GB": (81920.0, 312.0, 2039.0, 85.0),
    "A100-40GB": (40960.0, 312.0, 1555.0, 85.0),
    "L40S": (49152.0, 362.0, 864.0, 86.0),
    "L4": (24576.0, 121.0, 300.0, 88.0),
    "T4": (16384.0, 65.0, 300.0, 89.0),
}


@dataclass(frozen=True)
class GpuFeatureVector:
    gpu_model: str
    vram_mb: float
    fp16_tflops: float
    mem_bandwidth_gbps: float
    thermal_cap_c: float
    temperature_celsius: float
    power_utilization_ratio: float
    ecc_errors: int
    health_score: float
    thermal_stress_ratio: float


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


def extract_gpu_features(payload: dict[str, Any] | None) -> GpuFeatureVector:
    data = payload if isinstance(payload, dict) else {}
    telemetry = data.get("telemetry") if isinstance(data.get("telemetry"), dict) else {}

    raw_model = data.get("gpu_model") or telemetry.get("gpu_model")
    model = (
        str(raw_model).strip().upper()
        if raw_model is not None and str(raw_model).strip()
        else "H100-SXM5"
    )
    model = model.replace("_", "-")

    vram_mb, tflops, bw_gbps, thermal_cap = _GPU_SPECS.get(
        model, (81920.0, 500.0, 2000.0, 85.0)
    )

    override_vram = (
        data.get("gpu_memory_mb")
        if data.get("gpu_memory_mb") is not None
        else telemetry.get("gpu_memory_mb")
    )
    if override_vram is not None:
        vram_mb = _safe_float(override_vram, vram_mb, min_val=1024.0, max_val=1_048_576.0)

    raw_temp = (
        data.get("temperature_celsius")
        if data.get("temperature_celsius") is not None
        else telemetry.get("temperature_celsius")
    )
    temp_c = _safe_float(raw_temp, 58.0, min_val=0.0, max_val=130.0)

    raw_power = (
        data.get("power_utilization_ratio")
        if data.get("power_utilization_ratio") is not None
        else telemetry.get("power_utilization_ratio")
    )
    power_ratio = _safe_float(raw_power, 0.65, min_val=0.0, max_val=1.25)

    raw_ecc = (
        data.get("ecc_errors")
        if data.get("ecc_errors") is not None
        else telemetry.get("ecc_errors")
    )
    ecc_errors = _safe_int(raw_ecc, 0, min_val=0, max_val=1_000_000)

    raw_health = (
        data.get("health_score")
        if data.get("health_score") is not None
        else telemetry.get("health_score")
    )
    health_score = _safe_float(raw_health, 98.0, min_val=0.0, max_val=100.0)

    thermal_stress = max(0.0, round(temp_c / max(1.0, thermal_cap), 4))

    return GpuFeatureVector(
        gpu_model=model,
        vram_mb=vram_mb,
        fp16_tflops=tflops,
        mem_bandwidth_gbps=bw_gbps,
        thermal_cap_c=thermal_cap,
        temperature_celsius=temp_c,
        power_utilization_ratio=power_ratio,
        ecc_errors=ecc_errors,
        health_score=health_score,
        thermal_stress_ratio=thermal_stress,
    )