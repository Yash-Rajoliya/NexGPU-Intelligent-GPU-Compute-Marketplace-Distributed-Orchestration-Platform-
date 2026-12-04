from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True)
class ConfidenceInterval:
    confidence_level: float
    lower_bound: float
    upper_bound: float
    margin_of_error: float


def compute_confidence_interval(
    point_estimate: float,
    confidence_level: float = 0.90,
    relative_spread: float = 0.15,
    historical_samples: int = 0,
) -> ConfidenceInterval:
    cl = max(0.50, min(0.99, float(confidence_level)))
    z_score = {
        0.80: 1.282,
        0.90: 1.645,
        0.95: 1.960,
        0.99: 2.576,
    }.get(round(cl, 2), 1.645)

    sample_dampener = max(0.65, 1.0 - min(0.35, historical_samples * 0.02))
    margin = max(0.0, point_estimate * relative_spread * (z_score / 1.645) * sample_dampener)
    lower = max(0.0, round(point_estimate - margin, 2))
    upper = round(point_estimate + margin, 2)

    return ConfidenceInterval(
        confidence_level=cl,
        lower_bound=lower,
        upper_bound=upper,
        margin_of_error=round(margin, 2),
    )