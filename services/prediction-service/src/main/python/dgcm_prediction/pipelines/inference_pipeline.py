
"""Dispatch inference requests to registered prediction models."""

from typing import Any

from features.capacity_features import build_capacity_features
from features.gpu_features import build_gpu_features
from features.market_features import build_market_features
from features.workload_features import build_workload_features
from models.model_registry import registry


def run_prediction(
    prediction_type: str,
    payload: dict[str, Any],
) -> dict[str, Any]:
    if not isinstance(payload, dict):
        raise ValueError("payload must be an object")

    if prediction_type == "workload_duration":
        features = build_workload_features(payload)
        model = registry.get("workload-duration")
        result = model.predict(
            estimated_work_units=features["estimated_work_units"],
            gpu_count=int(features["gpu_count"]),
            historical_seconds_per_unit=float(
                payload.get("historical_seconds_per_unit", 1.0)
            ),
            utilization_factor=float(payload.get("utilization_factor", 1.0)),
        )
        return {
            "prediction_type": prediction_type,
            "prediction": result.predicted_seconds,
            "unit": "seconds",
            "interval": {
                "lower": result.lower_seconds,
                "upper": result.upper_seconds,
            },
            "model_name": result.model_name,
            "features": features,
        }

    if prediction_type == "gpu_memory":
        features = build_workload_features(payload)
        gpu_features = build_gpu_features(payload)
        model = registry.get("gpu-memory")
        result = model.predict(
            model_parameters_billions=features["model_parameters_billions"],
            bytes_per_parameter=float(payload.get("bytes_per_parameter", 2.0)),
            batch_size=int(features["batch_size"]),
            activation_gib_per_sample=float(
                payload.get("activation_gib_per_sample", 0.5)
            ),
            optimizer_multiplier=float(payload.get("optimizer_multiplier", 1.0)),
            overhead_fraction=float(payload.get("overhead_fraction", 0.15)),
        )
        return {
            "prediction_type": prediction_type,
            "prediction": result.predicted_gib,
            "unit": "GiB",
            "interval": {
                "lower": result.lower_gib,
                "upper": result.upper_gib,
            },
            "model_name": result.model_name,
            "features": {**features, **gpu_features},
        }

    if prediction_type == "capacity_demand":
        features = build_capacity_features(payload)
        model = registry.get("capacity-demand")
        observations = payload.get("recent_observations")
        if observations is not None:
            if not isinstance(observations, list):
                raise ValueError("recent_observations must be a list")
            forecast = model.predict(recent_observations=observations)
        else:
            forecast = model.predict()
        return {
            "prediction_type": prediction_type,
            "prediction": forecast.predicted_gpu_count,
            "unit": "GPUs",
            "model_name": forecast.model_name,
            "features": features,
        }

    if prediction_type == "market_price":
        features = build_market_features(payload)
        model = registry.get("market-price")
        observations = payload.get("historical_hourly_rates", [])
        if not isinstance(observations, list):
            raise ValueError("historical_hourly_rates must be a list")
        for rate in observations:
            model.add_observation(float(rate))
        if not model._rates and features["baseline_hourly_rate"] > 0:
            model.add_observation(features["baseline_hourly_rate"])
        result = model.predict(utilization=features["utilization"])
        return {
            "prediction_type": prediction_type,
            "prediction": result.predicted_hourly_rate,
            "unit": "currency/GPU-hour",
            "interval": {
                "lower": result.lower_hourly_rate,
                "upper": result.upper_hourly_rate,
            },
            "model_name": result.model_name,
            "comparable_observations": result.comparable_observations,
            "features": features,
        }

    raise ValueError(
        "Unsupported prediction_type. Expected one of: "
        "workload_duration, gpu_memory, capacity_demand, market_price"
    )
