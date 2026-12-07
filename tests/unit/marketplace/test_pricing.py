from __future__ import annotations

from datetime import datetime, timezone

import pytest

from simulator.generators.market_generator import MarketGenerator
from simulator.models.gpu import GPU, GPUState


def _sample_gpus() -> list[GPU]:
    now = datetime(2026, 12, 7, 12, 0, 0, tzinfo=timezone.utc)
    return [
        GPU(
            id="gpu-001",
            provider_id="prov-01",
            cluster_id="cluster-01",
            model="H100",
            memory_gib=80,
            performance_units=450,
            hourly_cost=4.50,
            region="ap-south-1",
            state=GPUState.AVAILABLE,
        ),
        GPU(
            id="gpu-002",
            provider_id="prov-01",
            cluster_id="cluster-01",
            model="A100-80GB",
            memory_gib=80,
            performance_units=280,
            hourly_cost=2.80,
            region="us-east-1",
            state=GPUState.ALLOCATED,
        ),
    ]


def test_market_snapshot_pricing_and_availability():
    gpus = _sample_gpus()
    ts = datetime(2026, 12, 7, 12, 0, 0, tzinfo=timezone.utc)

    gen = MarketGenerator(seed=101)
    snap = gen.generate(gpus, at=ts, demand_multiplier=1.25)

    assert snap.timestamp == ts
    assert snap.demand_multiplier == 1.25
    assert len(snap.offers) == 2

    offers_by_id = {offer.gpu_id: offer for offer in snap.offers}
    assert offers_by_id["gpu-001"].available is True
    assert offers_by_id["gpu-002"].available is False
    assert offers_by_id["gpu-001"].hourly_price > 0
    assert offers_by_id["gpu-002"].hourly_price > 0

    assert snap.min_price == min(o.hourly_price for o in snap.offers)
    assert snap.max_price == max(o.hourly_price for o in snap.offers)
    assert snap.average_price == pytest.approx(
        sum(o.hourly_price for o in snap.offers) / len(snap.offers),
        rel=1e-4,
    )


def test_market_generator_rejects_negative_demand_multiplier():
    gen = MarketGenerator(seed=101)
    with pytest.raises(ValueError, match="demand_multiplier"):
        gen.generate(_sample_gpus(), demand_multiplier=-0.5)