"""Centralized state registry with clean reset and snapshot support."""

from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime
from typing import Any

from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU, GPUState
from simulator.models.provider import Provider, ProviderStatus
from simulator.models.workload import Workload, WorkloadStatus


@dataclass
class SimulationStateManager:
    """Tracks mutable domain entities, status transitions, and clean resets."""

    providers: dict[str, Provider] = field(default_factory=dict)
    clusters: dict[str, Cluster] = field(default_factory=dict)
    gpus: dict[str, GPU] = field(default_factory=dict)
    workloads: dict[str, Workload] = field(default_factory=dict)
    last_updated: datetime | None = None

    def configure(
        self,
        *,
        providers: dict[str, Provider] | None = None,
        clusters: dict[str, Cluster] | None = None,
        gpus: dict[str, GPU] | None = None,
        workloads: dict[str, Workload] | None = None,
    ) -> None:
        if providers is not None:
            self.providers = providers
        if clusters is not None:
            self.clusters = clusters
        if gpus is not None:
            self.gpus = gpus
        if workloads is not None:
            self.workloads = workloads

    def reset_for_run(self, start_time: datetime) -> None:
        """Reset transient workload and hardware state before a fresh simulation run."""
        for provider in self.providers.values():
            provider.status = ProviderStatus.ACTIVE

        for cluster in self.clusters.values():
            cluster.healthy = True

        for gpu in self.gpus.values():
            gpu.state = GPUState.AVAILABLE
            gpu.allocated_workload_id = None

        for workload in self.workloads.values():
            workload.status = WorkloadStatus.QUEUED
            workload.started_at = None
            workload.completed_at = None
            workload.runtime_seconds = 0
            workload.queue_wait_seconds = 0.0
            workload.total_cost = 0.0
            workload.failure_count = 0
            workload.assigned_gpu_ids = []
            workload.assigned_provider_id = None
            workload.assigned_region = None

        self.last_updated = start_time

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