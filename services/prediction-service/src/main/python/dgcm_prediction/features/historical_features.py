from __future__ import annotations

from dataclasses import dataclass
from typing import Any


@dataclass(frozen=True)
class HistoricalFeatureVector:
    sample_count: int
    avg_duration_seconds: float
    avg_peak_memory_mb: float
    historical_failure_rate: float
    avg_step_time_ms: float


def extract_historical_features(payload: dict[str, Any]) -> HistoricalFeatureVector:
    history = payload.get("historical_runs") or []
    if not isinstance(history, list) or len(history) == 0:
        return HistoricalFeatureVector(
            sample_count=0,
            avg_duration_seconds=0.0,
            avg_peak_memory_mb=0.0,
            historical_failure_rate=0.05,
            avg_step_time_ms=0.0,
        )

    durations: list[float] = []
    memories: list[float] = []
    step_times: list[float] = []
    failures = 0

    for item in history:
        if not isinstance(item, dict):
            continue
        if "duration_seconds" in item:
            durations.append(max(0.0, float(item["duration_seconds"])))
        if "peak_memory_mb" in item:
            memories.append(max(0.0, float(item["peak_memory_mb"])))
        if "step_time_ms" in item:
            step_times.append(max(0.0, float(item["step_time_ms"])))
        status = str(item.get("status", "COMPLETED")).upper()
        if status in {"FAILED", "OOM", "PREEMPTED", "ERROR"} or bool(item.get("failed", False)):
            failures += 1

    count = max(1, len(history))
    return HistoricalFeatureVector(
        sample_count=len(history),
        avg_duration_seconds=round(sum(durations) / len(durations), 2) if durations else 0.0,
        avg_peak_memory_mb=round(sum(memories) / len(memories), 2) if memories else 0.0,
        historical_failure_rate=round(min(1.0, failures / count), 4),
        avg_step_time_ms=round(sum(step_times) / len(step_times), 2) if step_times else 0.0,
    )