"""Apply provider failures and recovery to simulation state."""

from __future__ import annotations

from simulator.engine.capacity import CapacityManager
from simulator.models.provider import ProviderStatus


class FailureEngine:
    def __init__(self, capacity: CapacityManager) -> None:
        self.capacity = capacity
        self.failed_workload_ids: list[str] = []

    def fail_provider(self, provider_id: str) -> list[str]:
        provider = self.capacity.providers.get(provider_id)
        if provider is None:
            return []

        provider.status = ProviderStatus.FAILED
        provider.failure_count += 1
        affected = self.capacity.mark_provider_unhealthy(provider_id)
        self.failed_workload_ids.extend(affected)
        return affected

    def recover_provider(self, provider_id: str) -> None:
        provider = self.capacity.providers.get(provider_id)
        if provider is None:
            return

        provider.status = ProviderStatus.ACTIVE
        self.capacity.recover_provider(provider_id)