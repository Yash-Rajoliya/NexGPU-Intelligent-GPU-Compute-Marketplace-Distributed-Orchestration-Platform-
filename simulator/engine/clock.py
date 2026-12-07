"""Simulation clock management for deterministic and monotonic time progression."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass
class SimulationClock:
    """Timezone-aware simulation clock enforcing monotonic forward advancement."""

    current_time: datetime
    _last_requested_time: datetime

    def __init__(self, start_time: datetime | None = None) -> None:
        ts = start_time or datetime.now(timezone.utc)
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        utc_ts = ts.astimezone(timezone.utc)
        self.current_time = utc_ts
        self._last_requested_time = utc_ts

    def advance_to(self, target_time: datetime) -> datetime:
        if target_time.tzinfo is None:
            raise ValueError("target_time must be timezone-aware")
        utc_target = target_time.astimezone(timezone.utc)
        self._last_requested_time = utc_target
        if utc_target > self.current_time:
            self.current_time = utc_target
        return self.current_time

    def advance_by(self, seconds: float) -> datetime:
        if seconds < 0:
            raise ValueError("seconds cannot be negative")
        next_time = self.current_time + timedelta(seconds=seconds)
        self._last_requested_time = next_time
        self.current_time = next_time
        return self.current_time

    def elapsed_since(self, start_time: datetime) -> float:
        if start_time.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        return max(
            0.0,
            (self.current_time - start_time.astimezone(timezone.utc)).total_seconds(),
        )

    def reset(self, start_time: datetime | None = None) -> datetime:
        ts = start_time or self.current_time
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        utc_ts = ts.astimezone(timezone.utc)
        self.current_time = utc_ts
        self._last_requested_time = utc_ts
        return self.current_time