
"""Capacity feature extraction."""

from math import isfinite
from typing import Any


def build_capacity_features(payload: dict[str, Any]) -> dict[str, float]:
    available = float(payload.get("available_gpu_count", 0.0))
    allocated = float(payload.get("allocated_gpu_count", 0.0))
    pending = float(payload.get("pending_gpu_count", 0.0))
    recent_peak = float(payload.get("recent_peak_gpu_count", 0.0))

    features = {
        "available_gpu_count": available,
        "allocated_gpu_count": allocated,
        "pending_gpu_count": pending,
        "recent_peak_gpu_count": recent_peak,
    }

    if any(not isfinite(value) for value in features.values()):
        raise ValueError("Capacity features must be finite")
    if any(value < 0 for value in features.values()):
        raise ValueError("Capacity counts must be non-negative")

    features["total_observed_gpu_count"] = available + allocated
    features["demand_pressure"] = pending / max(available, 1.0)
    return features
