"""Simple cost-aware, gang-style GPU scheduler for simulation."""

from __future__ import annotations

from dataclasses import dataclass

from simulator.engine.capacity import CapacityManager
from simulator.engine.marketplace import MarketplaceEngine
from simulator.models.gpu import GPU
from simulator.models.workload import Workload, WorkloadStatus


PRIORITY_WEIGHT = {
    "critical": 4,
    "high": 3,
    "normal": 2,
    "low": 1,
}


@dataclass(frozen=True)
class Placement:
    workload_id: str
    gpu_ids: tuple[str, ...]
    provider_id: str
    region: str
    hourly_cost: float


class SchedulerEngine:
    def __init__(
        self,
        capacity: CapacityManager,
        marketplace: MarketplaceEngine,
    ) -> None:
        self.capacity = capacity
        self.marketplace = marketplace
        self.placements: dict[str, Placement] = {}

    def schedule(self, workload: Workload) -> Placement | None:
        if workload.status != WorkloadStatus.QUEUED:
            return None

        available = self.capacity.available_gpus()
        offers = {
            offer.gpu_id: offer
            for offer in (self.marketplace.snapshot.offers if self.marketplace.snapshot else [])
            if offer.available
        }

        # Gang scheduling is restricted to one provider, cluster, and region.
        groups: dict[tuple[str, str, str], list[GPU]] = {}
        for gpu in available:
            if gpu.memory_gib < workload.gpu_memory_gib:
                continue
            offer = offers.get(gpu.id)
            if offer is None or offer.hourly_price > workload.max_hourly_price:
                continue
            key = (gpu.provider_id, gpu.cluster_id, gpu.region)
            groups.setdefault(key, []).append(gpu)

        candidates: list[tuple[float, tuple[str, str, str], list[GPU]]] = []
        for key, gpus in groups.items():
            if len(gpus) < workload.gpu_count:
                continue
            # Choose the cheapest GPUs in a compatible group.
            ordered = sorted(
                gpus,
                key=lambda gpu: (
                    offers[gpu.id].hourly_price,
                    gpu.id,
                ),
            )[:workload.gpu_count]
            cost = sum(offers[gpu.id].hourly_price for gpu in ordered)
            candidates.append((cost, key, ordered))

        if not candidates:
            return None

        cost, (provider_id, _cluster_id, region), selected = min(
            candidates,
            key=lambda item: (item[0], item[1]),
        )
        gpu_ids = [gpu.id for gpu in selected]

        # CapacityManager validates and reserves the complete set atomically
        # within this single-process simulator.
        if not self.capacity.reserve(gpu_ids, workload.id):
            return None

        placement = Placement(
            workload_id=workload.id,
            gpu_ids=tuple(gpu_ids),
            provider_id=provider_id,
            region=region,
            hourly_cost=cost,
        )
        self.placements[workload.id] = placement
        workload.assigned_gpu_ids = gpu_ids
        workload.assigned_provider_id = provider_id
        workload.assigned_region = region
        return placement

    def release(self, workload: Workload) -> None:
        placement = self.placements.pop(workload.id, None)
        if placement:
            self.capacity.release(list(placement.gpu_ids), workload.id)

    @staticmethod
    def queue_order(workloads: list[Workload]) -> list[Workload]:
        return sorted(
            workloads,
            key=lambda workload: (
                -PRIORITY_WEIGHT.get(workload.priority, 2),
                workload.deadline,
                workload.submitted_at,
                workload.id,
            ),
        )