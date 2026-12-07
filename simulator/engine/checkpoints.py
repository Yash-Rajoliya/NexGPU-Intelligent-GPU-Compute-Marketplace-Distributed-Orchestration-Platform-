"""Checkpoint creation and simulated workload recovery."""

from __future__ import annotations

from simulator.generators.checkpoint_generator import CheckpointGenerator
from simulator.models.checkpoint import Checkpoint
from simulator.models.workload import Workload, WorkloadStatus


class CheckpointEngine:
    def __init__(
        self,
        *,
        generator: CheckpointGenerator | None = None,
    ) -> None:
        self.generator = generator or CheckpointGenerator()
        self.checkpoints: dict[str, Checkpoint] = {}
        self._sequence_by_workload: dict[str, int] = {}

    def create(self, workload: Workload) -> Checkpoint | None:
        if not workload.checkpointable or workload.gpu_count < 1:
            return None

        sequence = self._sequence_by_workload.get(workload.id, 0) + 1
        self._sequence_by_workload[workload.id] = sequence
        checkpoint = self.generator.generate(
            workload_id=workload.id,
            gpu_count=workload.gpu_count,
            elapsed_runtime_seconds=workload.runtime_seconds,
            sequence=sequence,
        )
        self.checkpoints[checkpoint.id] = checkpoint
        workload.checkpoint_ids.append(checkpoint.id)
        return checkpoint

    def latest_valid(self, workload_id: str) -> Checkpoint | None:
        candidates = [
            checkpoint
            for checkpoint in self.checkpoints.values()
            if checkpoint.workload_id == workload_id and checkpoint.valid
        ]
        return max(candidates, key=lambda item: item.sequence, default=None)

    def restore(self, workload: Workload) -> float:
        checkpoint = self.latest_valid(workload.id)
        if checkpoint is None:
            workload.runtime_seconds = 0
            return 0.0

        workload.runtime_seconds = min(
            checkpoint.runtime_seconds,
            workload.duration_seconds,
        )
        return checkpoint.restore_seconds

    def invalidate(self, checkpoint_id: str) -> bool:
        checkpoint = self.checkpoints.get(checkpoint_id)
        if checkpoint is None:
            return False
        checkpoint.valid = False
        return True