
"""Prometheus metrics for prediction requests."""

from prometheus_client import Counter, Histogram


PREDICTION_REQUESTS = Counter(
    "dgcm_prediction_requests_total",
    "Number of prediction requests",
    ["prediction_type", "status"],
)

PREDICTION_DURATION = Histogram(
    "dgcm_prediction_duration_seconds",
    "Prediction request duration in seconds",
    ["prediction_type"],
    buckets=(0.005, 0.01, 0.025, 0.05, 0.1, 0.25, 0.5, 1, 2.5, 5, 10),
)


def record_prediction(
    *,
    prediction_type: str,
    status: str,
    duration_seconds: float,
) -> None:
    """Record one completed prediction request."""
    safe_type = prediction_type[:64]
    safe_status = status if status in {
        "success",
        "invalid_input",
        "error",
    } else "error"

    PREDICTION_REQUESTS.labels(
        prediction_type=safe_type,
        status=safe_status,
    ).inc()

    PREDICTION_DURATION.labels(
        prediction_type=safe_type,
    ).observe(max(0.0, duration_seconds))
