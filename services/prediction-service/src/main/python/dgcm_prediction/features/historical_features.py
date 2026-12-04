from __future__ import annotations

import math
from dataclasses import dataclass
from typing import Any


@dataclass(frozen=True)
class HistoricalFeatureVector:
    sample_count: int
    avg_duration_seconds: float
    avg_peak_memory_mb: float
    historical_failure_rate: float
    avg_step_time_ms: float


def _parse_non_negative_float(val: Any) -> float | None:
    if val is None:
        return None
    try:
        parsed = float(val)
        if not math.isfinite(parsed):
            return None
        return max(0.0, parsed)
    except (TypeError, ValueError):
        return None


def extract_historical_features(payload: dict[str, Any] | None) -> HistoricalFeatureVector:
    data = payload if isinstance(payload, dict) else {}
    history = data.get("historical_runs")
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
    valid_samples = 0
    failures = 0

    for item in history:
        if not isinstance(item, dict):
            continue
        valid_samples += 1

        dur = _parse_non_negative_float(item.get("duration_seconds"))
        if dur is not None:
            durations.append(dur)

        mem = _parse_non_negative_float(item.get("peak_memory_mb"))
        if mem is not None:
            memories.append(mem)

        step_ms = _parse_non_negative_float(item.get("step_time_ms"))
        if step_ms is not None:
            step_times.append(step_ms)

        raw_status = item.get("status")
        status = (
            str(raw_status).strip().upper()
            if raw_status is not None
            else "COMPLETED"
        )
        if status in {"FAILED", "OOM", "PREEMPTED", "ERROR"} or bool(
            item.get("failed", False)
        ):
            failures += 1

    if valid_samples == 0:
        return HistoricalFeatureVector(
            sample_count=0,
            avg_duration_seconds=0.0,
            avg_peak_memory_mb=0.0,
            historical_failure_rate=0.05,
            avg_step_time_ms=0.0,
        )

    return HistoricalFeatureVector(
        sample_count=valid_samples,
        avg_duration_seconds=(
            round(sum(durations) / len(durations), 2) if durations else 0.0
        ),
        avg_peak_memory_mb=(
            round(sum(memories) / len(memories), 2) if memories else 0.0
        ),
        historical_failure_rate=round(min(1.0, max(0.0, failures / valid_samples)), 4),
        avg_step_time_ms=(
            round(sum(step_times) / len(step_times), 2) if step_times else 0.0
        ),
    )