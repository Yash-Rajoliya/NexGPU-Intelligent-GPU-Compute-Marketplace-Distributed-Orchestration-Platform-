"""Generate checkpoint timing and restore-cost estimates."""

from __future__ import annotations

import random

from simulator.models.checkpoint import Checkpoint


class CheckpointGenerator:
    def __init__(self, *, seed: int = 47) -> None:
        self.random = random.Random(seed)

    def generate(
        self,
        *,
        workload_id: str,
        gpu_count: int,
        elapsed_runtime_seconds: int,
        sequence: int,
    ) -> Checkpoint:
        if gpu_count < 1:
            raise ValueError("gpu_count must be positive")
        if elapsed_runtime_seconds < 0:
            raise ValueError("elapsed runtime cannot be negative")
        if sequence < 1:
            raise ValueError("sequence must be positive")

        # Synthetic checkpoint size model; not a framework-specific estimate.
        size_gib = round(
            gpu_count * self.random.uniform(1.0, 8.0),
            3,
        )
        transfer_mib_per_second = self.random.uniform(100, 800)
        restore_seconds = size_gib * 1024 / transfer_mib_per_second

        return Checkpoint(
            id=f"{workload_id}-checkpoint-{sequence:04d}",
            workload_id=workload_id,
            sequence=sequence,
            runtime_seconds=elapsed_runtime_seconds,
            size_gib=size_gib,
            restore_seconds=round(restore_seconds, 2),
            valid=True,
        )