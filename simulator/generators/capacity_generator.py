"""Generate time-varying synthetic cluster capacity and utilization traces."""

from __future__ import annotations

import math
import random
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(frozen=True)
class CapacitySample:
    timestamp: datetime
    cluster_id: str
    total_gpus: int
    available_gpus: int
    reserved_gpus: int
    utilization_ratio: float


class CapacityGenerator:
    """Generate diurnal synthetic GPU availability snapshots for clusters."""

    def __init__(self, *, seed: int = 49) -> None:
        self.random = random.Random(seed)

    def generate_series(
        self,
        *,
        cluster_id: str,
        total_gpus: int,
        start: datetime | None = None,
        steps: int = 24,
        interval_seconds: int = 3600,
    ) -> list[CapacitySample]:
        if total_gpus < 1:
            raise ValueError("total_gpus must be positive")
        if steps < 1:
            raise ValueError("steps must be positive")
        if interval_seconds < 1:
            raise ValueError("interval_seconds must be positive")

        base = start or datetime.now(timezone.utc)
        samples: list[CapacitySample] = []

        for step in range(steps):
            ts = base + timedelta(seconds=step * interval_seconds)
            diurnal = 0.5 + 0.3 * math.sin((2.0 * math.pi * step) / max(1, steps))
            noise = self.random.uniform(-0.1, 0.1)
            util = min(0.95, max(0.05, diurnal + noise))
            reserved = min(total_gpus, max(0, int(round(total_gpus * util))))
            available = max(0, total_gpus - reserved)

            samples.append(
                CapacitySample(
                    timestamp=ts,
                    cluster_id=cluster_id,
                    total_gpus=total_gpus,
                    available_gpus=available,
                    reserved_gpus=reserved,
                    utilization_ratio=round(reserved / total_gpus, 4),
                )
            )

        return samples