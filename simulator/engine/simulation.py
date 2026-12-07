"""Top-level orchestration for the DGCM marketplace simulator."""

from __future__ import annotations

from datetime import datetime, timedelta, timezone
from typing import Any

from simulator.engine.capacity import CapacityManager
from simulator.engine.checkpoints import CheckpointEngine
from simulator.engine.event_loop import EventLoop, SimulationEvent
from simulator.engine.exporters import SimulationExporter
from simulator.engine.failures import FailureEngine
from simulator.engine.marketplace import MarketplaceEngine
from simulator.engine.scheduler import SchedulerEngine
from simulator.generators.market_generator import MarketGenerator
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU
from simulator.models.provider import Provider
from simulator.models.workload import Workload, WorkloadStatus


class Simulation:
    def __init__(
        self,
        *,
        start_time: datetime | None = None,
        providers: list[Provider],
        clusters: list[Cluster],
        gpus: list[GPU],
        workloads: list[Workload],
        demand_multiplier: float = 1.0,
    ) -> None:
        self.start_time = start_time or datetime.now(timezone.utc)
        if self.start_time.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")

        self.providers = {provider.id: provider for provider in providers}
        self.clusters = {cluster.id: cluster for cluster in clusters}
        self.gpus = {gpu.id: gpu for gpu in gpus}
        self.workloads = {workload.id: workload for workload in workloads}

        self.loop = EventLoop(start_time=self.start_time)
        self.capacity = CapacityManager(gpus, providers)
        self.marketplace = MarketplaceEngine(
            generator=MarketGenerator(),
            base_demand_multiplier=demand_multiplier,
        )
        self.scheduler = SchedulerEngine(self.capacity, self.marketplace)
        self.failures = FailureEngine(self.capacity)
        self.checkpoints = CheckpointEngine()
        self.exporter = SimulationExporter()

        self.metrics: dict[str, Any] = {
            "submitted": 0,
            "started": 0,
            "completed": 0,
            "failed": 0,
            "preempted": 0,
            "provider_failures": 0,
            "checkpoints_created": 0,
            "total_cost": 0.0,
            "placements": [],
            "events": [],
        }

        self.loop.register_handler("workload_submit", self._on_submit)
        self.loop.register_handler("workload_complete", self._on_complete)
        self.loop.register_handler("provider_failure", self._on_provider_failure)
        self.loop.register_handler("provider_recovery", self._on_provider_recovery)
        self.loop.register_handler("market_refresh", self._on_market_refresh)
        self.loop.register_handler("checkpoint", self._on_checkpoint)
        self.loop.register_handler("retry_schedule", self._on_retry_schedule)

    def schedule_initial_events(self) -> None:
        for workload in self.workloads.values():
            self.loop.schedule(
                SimulationEvent(
                    at=workload.submitted_at,
                    kind="workload_submit",
                    payload={"workload_id": workload.id},
                )
            )

        self.loop.schedule(
            SimulationEvent(
                at=self.start_time,
                kind="market_refresh",
                payload={},
            )
        )

    def run(self, *, until: datetime | None = None) -> dict[str, Any]:
        self.schedule_initial_events()
        self.loop.run(until=until)
        return self.result()

    def _record(self, kind: str, **fields: Any) -> None:
        self.metrics["events"].append({
            "at": self.loop.current_time.isoformat(),
            "kind": kind,
            **fields,
        })

    def _on_submit(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        self.metrics["submitted"] += 1
        self._record("workload_submitted", workload_id=workload.id)
        self._try_schedule(workload)

    def _try_schedule(self, workload: Workload) -> None:
        placement = self.scheduler.schedule(workload)
        if placement is None:
            self.loop.schedule(
                SimulationEvent(
                    at=self.loop.current_time + timedelta(seconds=30),
                    kind="retry_schedule",
                    payload={"workload_id": workload.id},
                )
            )
            return

        workload.status = WorkloadStatus.RUNNING
        workload.started_at = self.loop.current_time
        workload.queue_wait_seconds = (
            self.loop.current_time - workload.submitted_at
        ).total_seconds()

        self.metrics["started"] += 1
        self.metrics["placements"].append({
            "workload_id": workload.id,
            "provider_id": placement.provider_id,
            "region": placement.region,
            "gpu_ids": list(placement.gpu_ids),
            "hourly_cost": placement.hourly_cost,
        })
        self._record(
            "workload_started",
            workload_id=workload.id,
            provider_id=placement.provider_id,
            gpu_ids=list(placement.gpu_ids),
        )

        self.loop.schedule(
            SimulationEvent(
                at=self.loop.current_time
                + timedelta(seconds=workload.remaining_seconds),
                kind="workload_complete",
                payload={"workload_id": workload.id},
            )
        )

    def _on_retry_schedule(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        if workload.status != WorkloadStatus.QUEUED:
            return
        if self.loop.current_time >= workload.deadline:
            workload.status = WorkloadStatus.FAILED
            workload.completed_at = self.loop.current_time
            self.metrics["failed"] += 1
            self._record("workload_deadline_exceeded", workload_id=workload.id)
            return
        self._try_schedule(workload)

    def _on_complete(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        if workload.status != WorkloadStatus.RUNNING:
            return

        workload.runtime_seconds = workload.duration_seconds
        workload.status = WorkloadStatus.SUCCEEDED
        workload.completed_at = self.loop.current_time

        placement = self.scheduler.placements.get(workload.id)
        if placement:
            elapsed_hours = workload.duration_seconds / 3600.0
            workload.total_cost = placement.hourly_cost * elapsed_hours
            self.metrics["total_cost"] += workload.total_cost

        self.scheduler.release(workload)
        self.metrics["completed"] += 1
        self._record(
            "workload_completed",
            workload_id=workload.id,
            cost=round(workload.total_cost, 6),
        )

    def _on_provider_failure(self, event: SimulationEvent) -> None:
        provider_id = event.payload["provider_id"]
        affected = self.failures.fail_provider(provider_id)
        self.metrics["provider_failures"] += 1
        self._record(
            "provider_failed",
            provider_id=provider_id,
            affected_workloads=affected,
        )

        for workload_id in affected:
            workload = self.workloads.get(workload_id)
            if workload is None or workload.status != WorkloadStatus.RUNNING:
                continue

            # The failure interrupts this workload. Checkpointable workloads
            # may recover from the most recent checkpoint; others restart.
            self.scheduler.release(workload)
            workload.failure_count += 1
            workload.status = WorkloadStatus.PREEMPTED

            if workload.checkpointable:
                self.checkpoints.create(workload)
                self.metrics["checkpoints_created"] += 1
            self.checkpoints.restore(workload)

            workload.status = WorkloadStatus.QUEUED
            workload.assigned_gpu_ids = []
            workload.assigned_provider_id = None
            workload.assigned_region = None

            self.loop.schedule(
                SimulationEvent(
                    at=self.loop.current_time + timedelta(seconds=1),
                    kind="retry_schedule",
                    payload={"workload_id": workload.id},
                )
            )

    def _on_provider_recovery(self, event: SimulationEvent) -> None:
        provider_id = event.payload["provider_id"]
        self.failures.recover_provider(provider_id)
        self._record("provider_recovered", provider_id=provider_id)

    def _on_market_refresh(self, event: SimulationEvent) -> None:
        snapshot = self.marketplace.refresh(
            list(self.gpus.values()),
            at=self.loop.current_time,
        )
        self._record(
            "market_refreshed",
            offer_count=len(snapshot.offers),
            average_price=snapshot.average_price,
        )

    def _on_checkpoint(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        if workload.status != WorkloadStatus.RUNNING:
            return
        checkpoint = self.checkpoints.create(workload)
        if checkpoint:
            self.metrics["checkpoints_created"] += 1
            self._record(
                "checkpoint_created",
                workload_id=workload.id,
                checkpoint_id=checkpoint.id,
            )

    def result(self) -> dict[str, Any]:
        workload_statuses: dict[str, int] = {}
        for workload in self.workloads.values():
            workload_statuses[workload.status.value] = (
                workload_statuses.get(workload.status.value, 0) + 1
            )

        return {
            "start_time": self.start_time.isoformat(),
            "end_time": self.loop.current_time.isoformat(),
            "metrics": self.metrics,
            "workload_statuses": workload_statuses,
            "capacity": self.capacity.summary(),
            "pending_events": self.loop.pending_events,
        }