"""Aggregates simulation counters, costs, wait times, and ordered event traces."""

from __future__ import annotations

from dataclasses import dataclass, field
from typing import Any


@dataclass
class MetricsCollector:
    """Collects marketplace and GPU scheduling KPIs without duplicate drift."""

    submitted: int = 0
    started: int = 0
    completed: int = 0
    failed: int = 0
    preempted: int = 0
    provider_failures: int = 0
    checkpoints_created: int = 0
    total_cost: float = 0.0
    queue_wait_samples: list[float] = field(default_factory=list)
    placements: list[dict[str, Any]] = field(default_factory=list)
    events: list[dict[str, Any]] = field(default_factory=list)
    _seen_placement_keys: set[tuple[str, str, tuple[str, ...]]] = field(
        default_factory=set,
        repr=False,
    )

    def reset(self) -> None:
        self.submitted = 0
        self.started = 0
        self.completed = 0
        self.failed = 0
        self.preempted = 0
        self.provider_failures = 0
        self.checkpoints_created = 0
        self.total_cost = 0.0
        self.queue_wait_samples.clear()
        self.placements.clear()
        self.events.clear()
        self._seen_placement_keys.clear()

    def record_event(self, timestamp: str, kind: str, **fields: Any) -> None:
        self.events.append({
            "seq": len(self.events) + 1,
            "at": timestamp,
            "kind": kind,
            **fields,
        })

    def record_placement(
        self,
        *,
        workload_id: str,
        provider_id: str,
        region: str,
        gpu_ids: list[str],
        hourly_cost: float,
        queue_wait_seconds: float,
        timestamp: str = "",
    ) -> None:
        dedupe_key = (workload_id, provider_id, tuple(gpu_ids))
        if dedupe_key in self._seen_placement_keys:
            return
        self._seen_placement_keys.add(dedupe_key)

        self.started += 1
        self.queue_wait_samples.append(max(0.0, queue_wait_seconds))
        entry: dict[str, Any] = {
            "workload_id": workload_id,
            "provider_id": provider_id,
            "region": region,
            "gpu_ids": list(gpu_ids),
            "hourly_cost": round(float(hourly_cost), 6),
            "queue_wait_seconds": round(max(0.0, float(queue_wait_seconds)), 4),
        }
        if timestamp:
            entry["at"] = timestamp
        self.placements.append(entry)

    def record_cost(self, amount: float) -> None:
        if amount > 0:
            self.total_cost += float(amount)

    def as_dict(self) -> dict[str, Any]:
        avg_wait = (
            round(sum(self.queue_wait_samples) / len(self.queue_wait_samples), 4)
            if self.queue_wait_samples
            else 0.0
        )
        max_wait = (
            round(max(self.queue_wait_samples), 4)
            if self.queue_wait_samples
            else 0.0
        )
        completion_rate = (
            round(self.completed / self.submitted, 4)
            if self.submitted > 0
            else 0.0
        )
        return {
            "submitted": self.submitted,
            "started": self.started,
            "completed": self.completed,
            "failed": self.failed,
            "preempted": self.preempted,
            "provider_failures": self.provider_failures,
            "checkpoints_created": self.checkpoints_created,
            "total_cost": round(self.total_cost, 6),
            "completion_rate": completion_rate,
            "average_queue_wait_seconds": avg_wait,
            "max_queue_wait_seconds": max_wait,
            "placements": list(self.placements),
            "events": list(self.events),
        }