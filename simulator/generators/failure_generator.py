"""Generate reproducible provider and GPU failure events."""

from __future__ import annotations

import random
from datetime import datetime, timedelta

from simulator.engine.event_loop import SimulationEvent


class FailureGenerator:
    def __init__(self, *, seed: int = 46) -> None:
        self.random = random.Random(seed)

    def generate(
        self,
        *,
        start: datetime,
        duration_seconds: int,
        provider_ids: list[str],
        failure_rate_per_hour: float = 0.05,
        mean_recovery_seconds: int = 300,
    ) -> list[SimulationEvent]:
        if duration_seconds < 0:
            raise ValueError("duration_seconds cannot be negative")
        if failure_rate_per_hour < 0:
            raise ValueError("failure_rate_per_hour cannot be negative")
        if mean_recovery_seconds < 1:
            raise ValueError("mean_recovery_seconds must be positive")

        events: list[SimulationEvent] = []
        if not provider_ids:
            return events

        elapsed = 0.0
        while elapsed < duration_seconds:
            rate_per_second = failure_rate_per_hour / 3600.0
            if rate_per_second == 0:
                break

            elapsed += self.random.expovariate(rate_per_second)
            if elapsed >= duration_seconds:
                break

            provider_id = self.random.choice(provider_ids)
            failure_time = start + timedelta(seconds=elapsed)
            recovery = max(
                1,
                int(self.random.expovariate(1 / mean_recovery_seconds)),
            )

            events.append(
                SimulationEvent(
                    at=failure_time,
                    kind="provider_failure",
                    payload={"provider_id": provider_id},
                )
            )
            events.append(
                SimulationEvent(
                    at=failure_time + timedelta(seconds=recovery),
                    kind="provider_recovery",
                    payload={"provider_id": provider_id},
                )
            )

        return sorted(events, key=lambda event: event.at)