
"""Baseline workload-duration estimator."""

from dataclasses import dataclass
from math import isfinite


@dataclass(frozen=True)
class DurationPrediction:
    predicted_seconds: float
    lower_seconds: float
    upper_seconds: float
    model_name: str = "duration-baseline-v1"


class WorkloadDurationModel:
    """Estimate duration using historical duration per resource unit.

    This is a baseline heuristic, not a calibrated statistical confidence
    interval. Replace it with a validated trained model when sufficient
    representative history is available.
    """

    def predict(
        self,
        *,
        estimated_work_units: float,
        gpu_count: int,
        historical_seconds_per_unit: float = 1.0,
        utilization_factor: float = 1.0,
    ) -> DurationPrediction:
        values = (
            estimated_work_units,
            historical_seconds_per_unit,
            utilization_factor,
        )
        if not all(isfinite(value) for value in values):
            raise ValueError("Prediction inputs must be finite")
        if estimated_work_units < 0:
            raise ValueError("estimated_work_units must be non-negative")
        if gpu_count < 1:
            raise ValueError("gpu_count must be at least 1")
        if historical_seconds_per_unit <= 0:
            raise ValueError("historical_seconds_per_unit must be positive")
        if utilization_factor <= 0:
            raise ValueError("utilization_factor must be positive")

        estimate = (
            estimated_work_units
            * historical_seconds_per_unit
            * utilization_factor
            / gpu_count
        )
        return DurationPrediction(
            predicted_seconds=estimate,
            lower_seconds=estimate * 0.8,
            upper_seconds=estimate * 1.25,
        )
