# Prediction Data Model

## 1. Purpose

Define records for demand forecasts, capacity forecasts, price predictions,
and model provenance.

## 2. Forecast Run

Suggested fields:
- `id`
- `forecast_type`
- `region`
- `gpu_profile`
- `model_version_id`
- `input_window_start`
- `input_window_end`
- `forecast_horizon_seconds`
- `started_at`
- `finished_at`
- `run_state`
- `input_snapshot_ref`
- `output_artifact_ref`
- `evaluation_metadata`

## 3. Forecast Output

Suggested fields:
- `id`
- `forecast_run_id`
- `target_timestamp`
- `metric_name`
- `predicted_value`
- `lower_bound`
- `upper_bound`
- `unit`
- `confidence_score`

The metric and unit must be explicit. Confidence values must use a documented
scale and should not be interpreted as calibrated probabilities unless
validated as such.

## 4. Model Version

Suggested fields:
- `id`
- `model_name`
- `version`
- `artifact_ref`
- `feature_schema_version`
- `training_window_start`
- `training_window_end`
- `evaluation_summary`
- `created_at`
- `approval_state`

Record training and evaluation provenance. Model artifacts must be immutable
or versioned so an old forecast can be reproduced.

## 5. Input Data

Possible inputs:
- Historical workload submissions and completions
- GPU inventory and observed capacity
- Utilization and health metrics
- Listings, bids, and price history
- Region, time-of-day, and seasonality features

Use only data authorized for the intended prediction. Apply tenant aggregation,
minimization, and de-identification where appropriate.

## 6. Output Usage

Predictions may inform capacity planning, marketplace prices, and scheduling
policy. They must not override hard safety limits, authorization rules,
confirmed reservations, or contractual price constraints.

## 7. Quality Monitoring

Track:
- Forecast error by horizon and GPU profile
- Prediction freshness
- Feature drift
- Model and feature schema versions
- Missing or delayed input data
- Runtime and resource cost

Define fallback behavior when the model is unavailable or outside its
validated operating range.

## 8. Retention

Retain model versions and evaluation results according to reproducibility
needs. Raw feature data and detailed tenant-linked records should follow the
data-retention and privacy policies.