from __future__ import annotations

import math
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
    try:
        estimate = float(point_estimate)
        if not math.isfinite(estimate) or estimate < 0.0:
            estimate = 0.0
    except (TypeError, ValueError):
        estimate = 0.0

    try:
        cl = float(confidence_level)
        if not math.isfinite(cl):
            cl = 0.90
    except (TypeError, ValueError):
        cl = 0.90
    cl = max(0.50, min(0.99, cl))

    try:
        spread = float(relative_spread)
        if not math.isfinite(spread) or spread < 0.0:
            spread = 0.15
    except (TypeError, ValueError):
        spread = 0.15

    samples = max(0, int(historical_samples or 0))

    z_score = {
        0.80: 1.282,
        0.90: 1.645,
        0.95: 1.960,
        0.99: 2.576,
    }.get(round(cl, 2), 1.645)

    sample_dampener = max(0.65, 1.0 - min(0.35, samples * 0.02))
    margin = max(
        0.0, estimate * spread * (z_score / 1.645) * sample_dampener
    )
    lower = max(0.0, round(estimate - margin, 2))
    upper = max(lower, round(estimate + margin, 2))

    return ConfidenceInterval(
        confidence_level=cl,
        lower_bound=lower,
        upper_bound=upper,
        margin_of_error=round(margin, 2),
    )