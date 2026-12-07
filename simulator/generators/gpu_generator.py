"""Generate GPU inventory for synthetic providers and clusters."""

from __future__ import annotations

import random
from collections.abc import Sequence

from simulator.models.gpu import GPU, GPUState


GPU_PROFILES: dict[str, tuple[int, int, float]] = {
    # GPU model: memory GiB, approximate performance units, hourly cost.
    "A10": (24, 100, 0.70),
    "A100-40GB": (40, 250, 2.20),
    "A100-80GB": (80, 280, 2.80),
    "H100": (80, 450, 4.50),
    "H200": (141, 520, 5.40),
    "L4": (24, 90, 0.45),
}


class GPUGenerator:
    """Generate heterogeneous GPU inventory using a seeded RNG."""

    def __init__(
        self,
        *,
        seed: int = 43,
        models: Sequence[str] = ("A10", "A100-40GB", "A100-80GB", "H100", "L4"),
    ) -> None:
        if not models:
            raise ValueError("models cannot be empty")
        unknown = set(models) - set(GPU_PROFILES)
        if unknown:
            raise ValueError(f"unknown GPU models: {sorted(unknown)}")

        self.random = random.Random(seed)
        self.models = tuple(models)

    def generate(
        self,
        count: int,
        *,
        provider_id: str,
        cluster_id: str,
        region: str = "ap-south-1",
    ) -> list[GPU]:
        if count < 0:
            raise ValueError("count cannot be negative")

        gpus: list[GPU] = []
        for index in range(count):
            model = self.random.choice(self.models)
            memory, performance, cost = GPU_PROFILES[model]
            gpu = GPU(
                id=f"{cluster_id}-gpu-{index + 1:04d}",
                provider_id=provider_id,
                cluster_id=cluster_id,
                model=model,
                memory_gib=memory,
                performance_units=performance,
                hourly_cost=round(cost * self.random.uniform(0.9, 1.1), 4),
                region=region,
                state=GPUState.AVAILABLE,
            )
            gpus.append(gpu)
        return gpus