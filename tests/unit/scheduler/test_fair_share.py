from dataclasses import dataclass


@dataclass(frozen=True)
class TenantUsage:
    tenant_id: str
    allocated_gpus: int
    weight: float = 1.0


def dominant_share(usage: TenantUsage, total_gpus: int) -> float:
    if total_gpus <= 0:
        raise ValueError("total_gpus must be positive")
    if usage.allocated_gpus < 0 or usage.weight <= 0:
        raise ValueError("usage must be non-negative and weight positive")
    return usage.allocated_gpus / total_gpus / usage.weight


def choose_next_tenant(usages: list[TenantUsage], total_gpus: int) -> str | None:
    if not usages:
        return None
    return min(usages, key=lambda u: (dominant_share(u, total_gpus), u.tenant_id)).tenant_id


def test_tenant_with_lower_weighted_share_is_selected():
    tenants = [
        TenantUsage("tenant-a", allocated_gpus=8, weight=1),
        TenantUsage("tenant-b", allocated_gpus=2, weight=1),
    ]

    assert choose_next_tenant(tenants, total_gpus=10) == "tenant-b"


def test_weight_changes_effective_share():
    tenants = [
        TenantUsage("tenant-a", allocated_gpus=4, weight=1),
        TenantUsage("tenant-b", allocated_gpus=4, weight=2),
    ]

    assert choose_next_tenant(tenants, total_gpus=8) == "tenant-b"


def test_empty_queue_returns_none():
    assert choose_next_tenant([], total_gpus=10) is None