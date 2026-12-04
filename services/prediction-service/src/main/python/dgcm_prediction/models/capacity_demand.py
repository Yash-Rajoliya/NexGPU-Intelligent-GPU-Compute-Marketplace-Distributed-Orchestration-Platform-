
"""Capacity-demand forecasting using exponential smoothing."""

from dataclasses import dataclass
from math import isfinite


@dataclass(frozen=True)
class CapacityForecast:
    predicted_gpu_count: float
    previous_observation: float
    model_name: str = "capacity-demand-ema-v1"


class CapacityDemandModel:
    def __init__(self, alpha: float = 0.35):
        if not isfinite(alpha) or not 0 < alpha <= 1:
            raise ValueError("alpha must be in (0, 1]")
        self.alpha = alpha
        self._level: float | None = None

    def update(self, observed_gpu_count: float) -> float:
        if not isfinite(observed_gpu_count) or observed_gpu_count < 0:
            raise ValueError("observed_gpu_count must be finite and non-negative")

        if self._level is None:
            self._level = observed_gpu_count
        else:
            self._level = (
                self.alpha * observed_gpu_count
                + (1.0 - self.alpha) * self._level
            )
        return self._level

    def predict(self, recent_observations: list[float] | None = None) -> CapacityForecast:
        if recent_observations:
            for observation in recent_observations:
                self.update(observation)

        if self._level is None:
            raise ValueError("At least one capacity observation is required")

        return CapacityForecast(
            predicted_gpu_count=self._level,
            previous_observation=self._level,
        )
