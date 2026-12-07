"""Centralized state registry for providers, clusters, GPUs, and workloads."""

from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime
from typing import Any

from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU
from simulator.models.provider import Provider
from simulator.models.workload import Workload, WorkloadStatus


@dataclass
class SimulationStateManager:
    """Tracks mutable domain entities and status transitions across a run."""

    providers: dict[str, Provider] = field(default_factory=dict)
    clusters: dict[str, Cluster] = field(default_factory=dict)
    gpus: dict[str, GPU] = field(default_factory=dict)
    workloads: dict[str, Workload] = field(default_factory=dict)
    last_updated: datetime | None = None

    def mark_updated(self, at: datetime) -> None:
        self.last_updated = at

    def workload_status_counts(self) -> dict[str, int]:
        counts: dict[str, int] = {}
        for workload in self.workloads.values():
            key = workload.status.value
            counts[key] = counts.get(key, 0) + 1
        return counts

    def running_workloads(self) -> list[Workload]:
        return [
            w for w in self.workloads.values() if w.status == WorkloadStatus.RUNNING
        ]

    def queued_workloads(self) -> list[Workload]:
        return [
            w for w in self.workloads.values() if w.status == WorkloadStatus.QUEUED
        ]

    def summary(self) -> dict[str, Any]:
        return {
            "providers": len(self.providers),
            "clusters": len(self.clusters),
            "gpus": len(self.gpus),
            "workloads": len(self.workloads),
            "workload_statuses": self.workload_status_counts(),
            "last_updated": self.last_updated.isoformat() if self.last_updated else None,
        }