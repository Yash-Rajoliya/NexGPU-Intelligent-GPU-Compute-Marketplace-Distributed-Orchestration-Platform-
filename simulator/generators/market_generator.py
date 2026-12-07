"""Generate marketplace prices, offers, and demand conditions."""

from __future__ import annotations

import random
from datetime import datetime, timezone

from simulator.models.gpu import GPU
from simulator.models.market import MarketOffer, MarketSnapshot


class MarketGenerator:
    def __init__(self, *, seed: int = 45) -> None:
        self.random = random.Random(seed)

    def generate(
        self,
        gpus: list[GPU],
        *,
        at: datetime | None = None,
        demand_multiplier: float = 1.0,
    ) -> MarketSnapshot:
        if demand_multiplier < 0:
            raise ValueError("demand_multiplier cannot be negative")

        timestamp = at or datetime.now(timezone.utc)
        available_count = sum(1 for g in gpus if g.state.value == "available")
        scarcity_factor = 1.0
        if gpus:
            utilization = 1.0 - (available_count / len(gpus))
            scarcity_factor = 1.0 + (0.25 * max(0.0, utilization))

        offers = [
            MarketOffer(
                gpu_id=gpu.id,
                provider_id=gpu.provider_id,
                region=gpu.region,
                model=gpu.model,
                hourly_price=round(
                    gpu.hourly_cost
                    * demand_multiplier
                    * scarcity_factor
                    * self.random.uniform(0.90, 1.15),
                    4,
                ),
                available=gpu.state.value == "available",
            )
            for gpu in gpus
        ]
        prices = [offer.hourly_price for offer in offers]
        return MarketSnapshot(
            timestamp=timestamp,
            demand_multiplier=demand_multiplier,
            offers=offers,
            average_price=round(sum(prices) / len(prices), 4) if prices else 0.0,
            min_price=min(prices) if prices else 0.0,
            max_price=max(prices) if prices else 0.0,
        )