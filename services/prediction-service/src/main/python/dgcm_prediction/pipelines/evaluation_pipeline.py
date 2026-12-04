
"""Regression evaluation metrics with input validation."""

from math import isfinite, sqrt
from typing import Sequence


def evaluate_regression(
    actual: Sequence[float],
    predicted: Sequence[float],
) -> dict[str, float]:
    if len(actual) != len(predicted) or len(actual) == 0:
        raise ValueError("actual and predicted must have equal non-zero lengths")

    pairs = [(float(a), float(p)) for a, p in zip(actual, predicted)]
    if any(not isfinite(a) or not isfinite(p) for a, p in pairs):
        raise ValueError("Evaluation values must be finite")

    errors = [p - a for a, p in pairs]
    absolute_errors = [abs(error) for error in errors]
    squared_errors = [error * error for error in errors]

    mae = sum(absolute_errors) / len(pairs)
    rmse = sqrt(sum(squared_errors) / len(pairs))
    bias = sum(errors) / len(pairs)

    denominator = sum(abs(a) for a, _ in pairs)
    wape = (
        sum(absolute_errors) / denominator
        if denominator > 0
        else 0.0
    )

    smape_terms = [
        2.0 * abs(p - a) / (abs(a) + abs(p))
        for a, p in pairs
        if abs(a) + abs(p) > 0
    ]
    smape = (
        sum(smape_terms) / len(smape_terms)
        if smape_terms
        else 0.0
    )

    return {
        "mae": mae,
        "rmse": rmse,
        "bias": bias,
        "wape": wape,
        "smape": smape,
        "sample_count": float(len(pairs)),
    }
