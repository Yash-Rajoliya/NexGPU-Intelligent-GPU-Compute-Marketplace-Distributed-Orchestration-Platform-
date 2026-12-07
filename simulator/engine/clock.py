"""Simulation clock management for deterministic and real-time advancement."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass
class SimulationClock:
    """Monotonic-style timezone-aware clock for simulation event ordering."""

    current_time: datetime

    def __init__(self, start_time: datetime | None = None) -> None:
        ts = start_time or datetime.now(timezone.utc)
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        self.current_time = ts

    def advance_to(self, target_time: datetime) -> datetime:
        if target_time.tzinfo is None:
            raise ValueError("target_time must be timezone-aware")
        if target_time > self.current_time:
            self.current_time = target_time
        return self.current_time

    def advance_by(self, seconds: float) -> datetime:
        if seconds < 0:
            raise ValueError("seconds cannot be negative")
        self.current_time = self.current_time + timedelta(seconds=seconds)
        return self.current_time

    def elapsed_since(self, start_time: datetime) -> float:
        if start_time.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        return max(0.0, (self.current_time - start_time).total_seconds())