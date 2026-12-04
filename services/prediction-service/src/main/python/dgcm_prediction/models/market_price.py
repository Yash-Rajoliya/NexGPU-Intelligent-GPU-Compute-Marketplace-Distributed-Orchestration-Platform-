
"""Marketplace price estimator using recent comparable observations."""

from collections import deque
from dataclasses import dataclass
from math import isfinite
from statistics import median


@dataclass(frozen=True)
class MarketPricePrediction:
    predicted_hourly_rate: float
    lower_hourly_rate: float
    upper_hourly_rate: float
    comparable_observations: int
    model_name: str = "market-price-median-v1"


class MarketPriceModel:
    def __init__(self, history_limit: int = 1000):
        if history_limit < 1:
            raise ValueError("history_limit must be positive")
        self._rates: deque[float] = deque(maxlen=history_limit)

    def add_observation(self, hourly_rate: float) -> None:
        if not isfinite(hourly_rate) or hourly_rate < 0:
            raise ValueError("hourly_rate must be finite and non-negative")
        self._rates.append(hourly_rate)

    def predict(self, utilization: float = 0.5) -> MarketPricePrediction:
        if not isfinite(utilization) or not 0 <= utilization <= 1:
            raise ValueError("utilization must be between 0 and 1")
        if not self._rates:
            raise ValueError("At least one price observation is required")

        baseline = median(self._rates)
        multiplier = 0.75 + utilization * 0.5
        estimate = baseline * multiplier

        return MarketPricePrediction(
            predicted_hourly_rate=estimate,
            lower_hourly_rate=estimate * 0.8,
            upper_hourly_rate=estimate * 1.2,
            comparable_observations=len(self._rates),
        )
