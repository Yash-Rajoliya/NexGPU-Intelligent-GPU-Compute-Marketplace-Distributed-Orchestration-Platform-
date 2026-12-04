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


def extract_gpu_features(payload: dict[str, Any]) -> GpuFeatureVector:
    model = str(payload.get("gpu_model", "H100-SXM5")).strip().upper()
    vram_mb, tflops, bw_gbps, thermal_cap = _GPU_SPECS.get(
        model, (81920.0, 500.0, 2000.0, 85.0)
    )
    if payload.get("gpu_memory_mb"):
        vram_mb = float(payload["gpu_memory_mb"])

    temp_c = float(payload.get("temperature_celsius", 58.0))
    power_ratio = max(0.0, min(1.25, float(payload.get("power_utilization_ratio", 0.65))))
    ecc_errors = max(0, int(payload.get("ecc_errors", 0)))
    health_score = max(0.0, min(100.0, float(payload.get("health_score", 98.0))))
    thermal_stress = max(0.0, round(temp_c / thermal_cap, 4))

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