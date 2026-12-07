"""Synthetic marketplace offers and dynamic demand pricing."""

from __future__ import annotations

from datetime import datetime

from simulator.generators.market_generator import MarketGenerator
from simulator.models.gpu import GPU
from simulator.models.market import MarketOffer, MarketSnapshot


class MarketplaceEngine:
    def __init__(
        self,
        *,
        generator: MarketGenerator | None = None,
        base_demand_multiplier: float = 1.0,
        price_floor: float = 0.05,
        price_ceiling: float = 100.0,
    ) -> None:
        if base_demand_multiplier < 0:
            raise ValueError("base_demand_multiplier cannot be negative")
        if price_floor < 0 or price_ceiling < price_floor:
            raise ValueError("invalid price bounds")

        self.generator = generator or MarketGenerator()
        self.demand_multiplier = base_demand_multiplier
        self.price_floor = price_floor
        self.price_ceiling = price_ceiling
        self.snapshot: MarketSnapshot | None = None

    def set_demand(self, multiplier: float) -> None:
        if multiplier < 0:
            raise ValueError("demand multiplier cannot be negative")
        self.demand_multiplier = multiplier

    def refresh(self, gpus: list[GPU], *, at: datetime) -> MarketSnapshot:
        raw = self.generator.generate(
            gpus,
            at=at,
            demand_multiplier=self.demand_multiplier,
        )
        offers = [
            MarketOffer(
                gpu_id=offer.gpu_id,
                provider_id=offer.provider_id,
                region=offer.region,
                model=offer.model,
                hourly_price=min(
                    self.price_ceiling,
                    max(self.price_floor, offer.hourly_price),
                ),
                available=offer.available,
            )
            for offer in raw.offers
        ]
        prices = [offer.hourly_price for offer in offers]
        self.snapshot = MarketSnapshot(
            timestamp=at,
            demand_multiplier=self.demand_multiplier,
            offers=offers,
            average_price=sum(prices) / len(prices) if prices else 0.0,
            min_price=min(prices) if prices else 0.0,
            max_price=max(prices) if prices else 0.0,
        )
        return self.snapshot

    def price_for_gpu(self, gpu_id: str) -> float | None:
        if self.snapshot is None:
            return None
        offer = next(
            (item for item in self.snapshot.offers if item.gpu_id == gpu_id),
            None,
        )
        if offer is None or not offer.available:
            return None
        return offer.hourly_price