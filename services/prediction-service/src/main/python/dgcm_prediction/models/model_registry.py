from __future__ import annotations

from dataclasses import dataclass
from typing import Any

from dgcm_prediction.config.settings import settings
from dgcm_prediction.models.duration_model import DurationModel
from dgcm_prediction.models.failure_model import FailureModel
from dgcm_prediction.models.gpu_memory_model import GpuMemoryModel


@dataclass(frozen=True)
class RegisteredModelInfo:
    name: str
    version: str
    status: str
    description: str


class ModelRegistry:
    def __init__(self) -> None:
        self.gpu_memory_model = GpuMemoryModel(safety_headroom=settings.memory_safety_headroom)
        self.duration_model = DurationModel()
        self.failure_model = FailureModel()

    def list_models(self) -> list[dict[str, Any]]:
        models = [
            RegisteredModelInfo(
                name=self.gpu_memory_model.model_name,
                version=self.gpu_memory_model.version,
                status="READY",
                description="Predicts peak & recommended GPU VRAM usage and OOM risk",
            ),
            RegisteredModelInfo(
                name=self.duration_model.model_name,
                version=self.duration_model.version,
                status="READY",
                description="Predicts workload wall-clock duration, step time, and throughput",
            ),
            RegisteredModelInfo(
                name=self.failure_model.model_name,
                version=self.failure_model.version,
                status="READY",
                description="Predicts GPU/workload failure probability and checkpoint cadence",
            ),
        ]
        return [m.__dict__ for m in models]


model_registry = ModelRegistry()