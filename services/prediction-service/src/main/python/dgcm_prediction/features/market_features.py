
"""Marketplace feature extraction."""

from math import isfinite
from typing import Any


def build_market_features(payload: dict[str, Any]) -> dict[str, float]:
    utilization = float(payload.get("utilization", 0.5))
    supply = float(payload.get("available_gpu_count", 0.0))
    demand = float(payload.get("requested_gpu_count", 0.0))
    baseline_rate = float(payload.get("baseline_hourly_rate", 0.0))

    features = {
        "utilization": utilization,
        "available_gpu_count": supply,
        "requested_gpu_count": demand,
        "baseline_hourly_rate": baseline_rate,
    }

    if any(not isfinite(value) for value in features.values()):
        raise ValueError("Market features must be finite")
    if not 0 <= utilization <= 1:
        raise ValueError("utilization must be between 0 and 1")
    if supply < 0 or demand < 0 or baseline_rate < 0:
        raise ValueError("Supply, demand and rate must be non-negative")

    features["demand_supply_ratio"] = demand / max(supply, 1.0)
    return features
