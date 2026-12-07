"""Generate synthetic tenant workload bids and provider ask quotes."""

from __future__ import annotations

import random
from dataclasses import dataclass
from datetime import datetime, timezone

from simulator.models.workload import Workload


@dataclass(frozen=True)
class SyntheticBid:
    bid_id: str
    workload_id: str
    tenant_id: str
    gpu_count: int
    min_memory_gib: int
    max_hourly_price: float
    preferred_region: str
    submitted_at: datetime


class BidGenerator:
    """Generate reproducible tenant bids for marketplace auction cycles."""

    def __init__(
        self,
        *,
        seed: int = 48,
        regions: tuple[str, ...] = ("ap-south-1", "us-east-1", "eu-west-1"),
    ) -> None:
        if not regions:
            raise ValueError("at least one region is required")
        self.random = random.Random(seed)
        self.regions = regions

    def generate_for_workloads(
        self,
        workloads: list[Workload],
        *,
        aggressiveness: float = 1.0,
    ) -> list[SyntheticBid]:
        if aggressiveness <= 0:
            raise ValueError("aggressiveness must be positive")

        bids: list[SyntheticBid] = []
        for idx, wl in enumerate(workloads):
            jitter = self.random.uniform(0.85, 1.15)
            bid_price = round(wl.max_hourly_price * aggressiveness * jitter, 4)
            bids.append(
                SyntheticBid(
                    bid_id=f"bid-{idx + 1:05d}-{wl.id[:8]}",
                    workload_id=wl.id,
                    tenant_id=wl.tenant_id,
                    gpu_count=wl.gpu_count,
                    min_memory_gib=wl.gpu_memory_gib,
                    max_hourly_price=max(0.05, bid_price),
                    preferred_region=self.random.choice(self.regions),
                    submitted_at=wl.submitted_at or datetime.now(timezone.utc),
                )
            )
        return bids