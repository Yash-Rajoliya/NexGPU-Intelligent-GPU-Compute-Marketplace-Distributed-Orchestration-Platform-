"""Generate reproducible AI/ML workloads for marketplace simulations."""

from __future__ import annotations

import random
import uuid
from datetime import datetime, timedelta, timezone
from typing import Iterable

from simulator.models.workload import Workload, WorkloadStatus


class WorkloadGenerator:
    """Generate workloads with configurable resource and arrival distributions."""

    def __init__(
        self,
        *,
        seed: int = 42,
        tenant_count: int = 20,
        arrival_interval_seconds: float = 30.0,
        gpu_counts: tuple[int, ...] = (1, 2, 4, 8),
        memory_gib_values: tuple[int, ...] = (16, 24, 40, 80),
        duration_seconds_range: tuple[int, int] = (300, 7200),
        max_queue_wait_seconds: int = 900,
    ) -> None:
        if tenant_count < 1:
            raise ValueError("tenant_count must be positive")
        if arrival_interval_seconds <= 0:
            raise ValueError("arrival_interval_seconds must be positive")
        if not gpu_counts or any(count < 1 for count in gpu_counts):
            raise ValueError("gpu_counts must contain positive integers")
        if not memory_gib_values or any(mem < 1 for mem in memory_gib_values):
            raise ValueError("memory_gib_values must contain positive integers")
        if duration_seconds_range[0] < 1:
            raise ValueError("minimum workload duration must be positive")
        if duration_seconds_range[1] < duration_seconds_range[0]:
            raise ValueError("invalid duration_seconds_range")
        if max_queue_wait_seconds < 0:
            raise ValueError("max_queue_wait_seconds cannot be negative")

        self.random = random.Random(seed)
        self.tenant_count = tenant_count
        self.arrival_interval_seconds = arrival_interval_seconds
        self.gpu_counts = gpu_counts
        self.memory_gib_values = memory_gib_values
        self.duration_seconds_range = duration_seconds_range
        self.max_queue_wait_seconds = max_queue_wait_seconds

    def generate(
        self,
        count: int,
        *,
        start_time: datetime | None = None,
        tenant_ids: Iterable[str] | None = None,
    ) -> list[Workload]:
        """Generate workloads with reproducible arrival times and requirements."""
        if count < 0:
            raise ValueError("count cannot be negative")

        start = start_time or datetime.now(timezone.utc)
        if start.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")

        tenants = list(
            tenant_ids
            or [
                f"tenant-{index:03d}"
                for index in range(1, self.tenant_count + 1)
            ]
        )
        if not tenants:
            raise ValueError("at least one tenant is required")

        workloads: list[Workload] = []
        for index in range(count):
            jitter_seconds = self.random.uniform(
                0.0, self.arrival_interval_seconds * 0.25
            )
            arrival = start + timedelta(
                seconds=(index * self.arrival_interval_seconds) + jitter_seconds
            )
            gpu_count = self.random.choice(self.gpu_counts)
            duration = self.random.randint(*self.duration_seconds_range)
            priority = self.random.choices(
                population=["low", "normal", "high", "critical"],
                weights=[15, 55, 25, 5],
                k=1,
            )[0]

            workload = Workload(
                id=str(
                    uuid.uuid5(
                        uuid.NAMESPACE_URL,
                        f"dgcm:workload:{arrival.isoformat()}:{index}",
                    )
                ),
                tenant_id=self.random.choice(tenants),
                name=f"training-job-{index + 1:05d}",
                gpu_count=gpu_count,
                gpu_memory_gib=self.random.choice(self.memory_gib_values),
                duration_seconds=duration,
                submitted_at=arrival,
                deadline=arrival
                + timedelta(seconds=duration + self.max_queue_wait_seconds),
                priority=priority,
                max_hourly_price=self.random.choice([0.5, 1.0, 2.0, 4.0, 8.0]),
                checkpointable=self.random.random() < 0.75,
                status=WorkloadStatus.QUEUED,
            )
            workloads.append(workload)

        return workloads