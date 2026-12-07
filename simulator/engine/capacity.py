"""GPU allocation and provider capacity accounting."""

from __future__ import annotations

from collections import Counter

from simulator.models.gpu import GPU, GPUState
from simulator.models.provider import Provider, ProviderStatus


class CapacityManager:
    def __init__(
        self,
        gpus: list[GPU],
        providers: list[Provider],
    ) -> None:
        self.gpus = {gpu.id: gpu for gpu in gpus}
        self.providers = {provider.id: provider for provider in providers}

    def available_gpus(self) -> list[GPU]:
        return [
            gpu for gpu in self.gpus.values()
            if gpu.state == GPUState.AVAILABLE
            and self.providers.get(gpu.provider_id) is not None
            and self.providers[gpu.provider_id].status == ProviderStatus.ACTIVE
        ]

    def reserve(self, gpu_ids: list[str], workload_id: str) -> bool:
        if not gpu_ids or len(set(gpu_ids)) != len(gpu_ids):
            return False

        selected: list[GPU] = []
        for gpu_id in gpu_ids:
            gpu = self.gpus.get(gpu_id)
            if (
                gpu is None
                or gpu.state != GPUState.AVAILABLE
                or self.providers.get(gpu.provider_id) is None
                or self.providers[gpu.provider_id].status != ProviderStatus.ACTIVE
            ):
                return False
            selected.append(gpu)

        # Validate the full reservation before mutating any GPU.
        for gpu in selected:
            gpu.state = GPUState.ALLOCATED
            gpu.allocated_workload_id = workload_id
        return True

    def release(self, gpu_ids: list[str], workload_id: str) -> None:
        for gpu_id in gpu_ids:
            gpu = self.gpus.get(gpu_id)
            if gpu and gpu.allocated_workload_id == workload_id:
                gpu.allocated_workload_id = None
                if gpu.state == GPUState.ALLOCATED:
                    gpu.state = GPUState.AVAILABLE

    def mark_provider_unhealthy(self, provider_id: str) -> list[str]:
        affected: list[str] = []
        for gpu in self.gpus.values():
            if gpu.provider_id != provider_id:
                continue
            if gpu.allocated_workload_id:
                affected.append(gpu.allocated_workload_id)
            gpu.state = GPUState.UNHEALTHY
        return sorted(set(affected))

    def recover_provider(self, provider_id: str) -> None:
        provider = self.providers.get(provider_id)
        if provider is None:
            return
        for gpu in self.gpus.values():
            if gpu.provider_id == provider_id and gpu.state == GPUState.UNHEALTHY:
                gpu.state = GPUState.AVAILABLE
                gpu.allocated_workload_id = None

    def summary(self) -> dict[str, object]:
        by_state = Counter(gpu.state.value for gpu in self.gpus.values())
        by_model = Counter(gpu.model for gpu in self.gpus.values())
        return {
            "total_gpus": len(self.gpus),
            "states": dict(by_state),
            "models": dict(by_model),
            "available": sum(
                1 for gpu in self.available_gpus()
            ),
        }