"""Top-level simulation orchestrator with reset-safe state and metric aggregation."""

from __future__ import annotations

from datetime import datetime, timedelta, timezone
from typing import Any

from simulator.engine.capacity import CapacityManager
from simulator.engine.checkpoints import CheckpointEngine
from simulator.engine.event_engine import EventEngine
from simulator.engine.event_loop import SimulationEvent
from simulator.engine.exporters import SimulationExporter
from simulator.engine.failures import FailureEngine
from simulator.engine.marketplace import MarketplaceEngine
from simulator.engine.scheduler import SchedulerEngine
from simulator.generators.market_generator import MarketGenerator
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU
from simulator.models.provider import Provider
from simulator.models.workload import Workload, WorkloadStatus


class Simulator:
    """Orchestrates a deterministic, repeatable GPU marketplace simulation."""

    def __init__(
        self,
        *,
        start_time: datetime | None = None,
        providers: list[Provider],
        clusters: list[Cluster],
        gpus: list[GPU],
        workloads: list[Workload],
        demand_multiplier: float = 1.0,
        retry_delay_seconds: int = 30,
        market_refresh_interval_seconds: int = 300,
    ) -> None:
        ts = start_time or datetime.now(timezone.utc)
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        if retry_delay_seconds < 1:
            raise ValueError("retry_delay_seconds must be positive")
        if market_refresh_interval_seconds < 1:
            raise ValueError("market_refresh_interval_seconds must be positive")

        self.start_time = ts.astimezone(timezone.utc)
        self.retry_delay_seconds = retry_delay_seconds
        self.market_refresh_interval_seconds = market_refresh_interval_seconds

        self.providers = {provider.id: provider for provider in providers}
        self.clusters = {cluster.id: cluster for cluster in clusters}
        self.gpus = {gpu.id: gpu for gpu in gpus}
        self.workloads = {workload.id: workload for workload in workloads}

        self.engine = EventEngine(start_time=self.start_time)
        self.engine.state.configure(
            providers=self.providers,
            clusters=self.clusters,
            gpus=self.gpus,
            workloads=self.workloads,
        )
        self.loop = self.engine.loop
        self.capacity = CapacityManager(gpus, providers)
        self.marketplace = MarketplaceEngine(
            generator=MarketGenerator(),
            base_demand_multiplier=demand_multiplier,
        )
        self.scheduler = SchedulerEngine(self.capacity, self.marketplace)
        self.failures = FailureEngine(self.capacity)
        self.checkpoints = CheckpointEngine()
        self.exporter = SimulationExporter()

        self._initial_scheduled = False
        self.metrics: dict[str, Any] = self.engine.metrics.as_dict()
        self._register_handlers()

    def _register_handlers(self) -> None:
        self.engine.register_handler("workload_submit", self._on_submit)
        self.engine.register_handler("workload_complete", self._on_complete)
        self.engine.register_handler("provider_failure", self._on_provider_failure)
        self.engine.register_handler("provider_recovery", self._on_provider_recovery)
        self.engine.register_handler("market_refresh", self._on_market_refresh)
        self.engine.register_handler("checkpoint", self._on_checkpoint)
        self.engine.register_handler("retry_schedule", self._on_retry_schedule)

    def reset(self, start_time: datetime | None = None) -> None:
        ts = start_time or self.start_time
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        self.start_time = ts.astimezone(timezone.utc)
        self.engine.reset(self.start_time)
        self.loop = self.engine.loop
        self.capacity = CapacityManager(list(self.gpus.values()), list(self.providers.values()))
        self.scheduler = SchedulerEngine(self.capacity, self.marketplace)
        self.failures = FailureEngine(self.capacity)
        self.checkpoints = CheckpointEngine()
        self._register_handlers()
        self._initial_scheduled = False
        self._sync_metrics()

    def schedule_initial_events(self, *, until: datetime | None = None) -> None:
        if self._initial_scheduled:
            return
        self._initial_scheduled = True

        for workload in self.workloads.values():
            self.engine.schedule(
                SimulationEvent(
                    at=workload.submitted_at,
                    kind="workload_submit",
                    payload={"workload_id": workload.id},
                )
            )

        self.engine.schedule(
            SimulationEvent(
                at=self.start_time,
                kind="market_refresh",
                payload={"until": until.isoformat() if until else None},
            )
        )

    def run(self, *, until: datetime | None = None) -> dict[str, Any]:
        if self._initial_scheduled:
            self.reset(self.start_time)
        self.schedule_initial_events(until=until)
        self.engine.run(until=until)
        return self.result()

    def _sync_metrics(self) -> None:
        self.metrics = self.engine.metrics.as_dict()

    def _record(self, kind: str, **fields: Any) -> None:
        self.engine.record(kind, **fields)
        self._sync_metrics()

    def _on_submit(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        self.engine.metrics.submitted += 1
        self._record("workload_submitted", workload_id=workload.id)
        self._try_schedule(workload)

    def _try_schedule(self, workload: Workload) -> None:
        placement = self.scheduler.schedule(workload)
        if placement is None:
            retry_at = self.loop.current_time + timedelta(seconds=self.retry_delay_seconds)
            if retry_at <= workload.deadline:
                self.engine.schedule(
                    SimulationEvent(
                        at=retry_at,
                        kind="retry_schedule",
                        payload={"workload_id": workload.id},
                    )
                )
            else:
                workload.status = WorkloadStatus.FAILED
                workload.completed_at = self.loop.current_time
                self.engine.metrics.failed += 1
                self._record("workload_deadline_exceeded", workload_id=workload.id)
            return

        workload.status = WorkloadStatus.RUNNING
        workload.started_at = self.loop.current_time
        workload.queue_wait_seconds = max(
            0.0,
            (self.loop.current_time - workload.submitted_at).total_seconds(),
        )

        self.engine.metrics.record_placement(
            workload_id=workload.id,
            provider_id=placement.provider_id,
            region=placement.region,
            gpu_ids=list(placement.gpu_ids),
            hourly_cost=placement.hourly_cost,
            queue_wait_seconds=workload.queue_wait_seconds,
            timestamp=self.loop.current_time.isoformat(),
        )
        self._record(
            "workload_started",
            workload_id=workload.id,
            provider_id=placement.provider_id,
            gpu_ids=list(placement.gpu_ids),
        )

        self.engine.schedule(
            SimulationEvent(
                at=self.loop.current_time
                + timedelta(seconds=max(1, workload.remaining_seconds)),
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
            self.engine.metrics.failed += 1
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
            workload.total_cost = round(placement.hourly_cost * elapsed_hours, 6)
            self.engine.metrics.record_cost(workload.total_cost)

        self.scheduler.release(workload)
        self.engine.metrics.completed += 1
        self._record(
            "workload_completed",
            workload_id=workload.id,
            cost=workload.total_cost,
        )

    def _on_provider_failure(self, event: SimulationEvent) -> None:
        provider_id = event.payload["provider_id"]
        affected = self.failures.fail_provider(provider_id)
        self.engine.metrics.provider_failures += 1
        self._record(
            "provider_failed",
            provider_id=provider_id,
            affected_workloads=affected,
        )

        for workload_id in affected:
            workload = self.workloads.get(workload_id)
            if workload is None or workload.status != WorkloadStatus.RUNNING:
                continue

            self.scheduler.release(workload)
            workload.failure_count += 1
            workload.status = WorkloadStatus.PREEMPTED
            self.engine.metrics.preempted += 1

            if workload.checkpointable:
                self.checkpoints.create(workload)
                self.engine.metrics.checkpoints_created += 1
            self.checkpoints.restore(workload)

            workload.status = WorkloadStatus.QUEUED
            workload.assigned_gpu_ids = []
            workload.assigned_provider_id = None
            workload.assigned_region = None

            self.engine.schedule(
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

        until_str = event.payload.get("until")
        next_at = self.loop.current_time + timedelta(
            seconds=self.market_refresh_interval_seconds
        )
        if until_str:
            until_dt = datetime.fromisoformat(until_str)
            if next_at > until_dt:
                return

        self.engine.schedule(
            SimulationEvent(
                at=next_at,
                kind="market_refresh",
                payload={"until": until_str},
            )
        )

    def _on_checkpoint(self, event: SimulationEvent) -> None:
        workload = self.workloads[event.payload["workload_id"]]
        if workload.status != WorkloadStatus.RUNNING:
            return
        checkpoint = self.checkpoints.create(workload)
        if checkpoint:
            self.engine.metrics.checkpoints_created += 1
            self._record(
                "checkpoint_created",
                workload_id=workload.id,
                checkpoint_id=checkpoint.id,
            )

    def result(self) -> dict[str, Any]:
        self._sync_metrics()
        workload_statuses = self.engine.state.workload_status_counts()

        return {
            "start_time": self.start_time.isoformat(),
            "end_time": self.loop.current_time.isoformat(),
            "metrics": self.metrics,
            "workload_statuses": workload_statuses,
            "capacity": self.capacity.summary(),
            "pending_events": self.loop.pending_events,
        }