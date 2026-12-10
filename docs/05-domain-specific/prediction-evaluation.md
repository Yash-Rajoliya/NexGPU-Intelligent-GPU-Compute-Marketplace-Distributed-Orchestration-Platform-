# Prediction Evaluation

## 1. Purpose

Establish a consistent evaluation framework for models that forecast GPU demand, capacity, workload duration, queue delay, interruption risk, and pricing-related signals.

A model should be evaluated both on statistical accuracy and on the operational consequences of using its predictions.

## 2. Evaluation principles

- Define the prediction target and horizon before selecting metrics.
- Use chronological splits for time-dependent data.
- Prevent leakage from post-outcome events.
- Compare against a simple baseline.
- Report results by relevant GPU class, region, and workload type.
- Measure uncertainty and performance under distribution shifts.
- Evaluate downstream operational impact before deployment.

## 3. Metrics by prediction task

### Demand and capacity forecasts

Use MAE, RMSE, and appropriate scaled errors. For sparse or zero-heavy series, document limitations of percentage-based metrics.

### Job duration

Use absolute and relative error, median error, and prediction-interval coverage. Separate completed jobs from interrupted or right-censored observations.

### Queue delay

Evaluate absolute error and calibration by queue size, priority, and resource class.

### Interruption risk

Use precision, recall, calibration, and time-dependent metrics appropriate to the event definition. Account for class imbalance.

### Price forecasts

Use absolute error and directional accuracy where relevant. Compare against a baseline and assess the financial impact of forecast errors.

## 4. Temporal evaluation

Use training windows that precede validation windows. For rolling-origin evaluation, repeatedly train on past data and predict a future horizon.

Avoid randomly mixing observations from the same workload run or time interval across training and validation when this would leak information.

## 5. Baselines

Compare models against simple, reproducible alternatives such as:
- Last-observation or seasonal-naive forecasts
- Historical median duration by workload class
- Fixed queue-delay heuristics
- Rule-based interruption estimates
- Current approved pricing policy

A complex model should demonstrate measurable benefit over an appropriate baseline.

## 6. Calibration and uncertainty

When a model produces intervals or probabilities, evaluate whether observed outcomes match the stated confidence. Track coverage by region, GPU class, and workload type.

A prediction interval is not a service-level guarantee. Define the assumptions and confidence interpretation explicitly.

## 7. Operational evaluation

Run offline replay or simulation to measure effects on placement success, queue wait, capacity shortage, interruption exposure, effective cost, utilization, and fairness.

Do not evaluate a pricing or scheduling model solely on its own predicted objective; use independent observed outcomes.

## 8. Robustness and drift

Test missing data, delayed events, changing GPU supply, provider outages, unusual demand spikes, and new workload classes. Monitor changes in input distributions and prediction error after deployment.

Define thresholds that trigger warnings, rollback, fallback, or retraining.

## 9. Acceptance criteria

Each model must have documented:
- Target and forecast horizon
- Dataset and evaluation period
- Baseline and metric results
- Segment-level performance
- Known limitations
- Runtime and availability requirements
- Rollout and rollback criteria
- Owner and approval record

Thresholds should be specific to the model's operational role rather than shared blindly across tasks.

## 10. Model comparison and reproducibility

Record dataset version, feature schema, source-code version, training configuration, random seeds where applicable, model artifact, and evaluation report.

Use the same evaluation protocol when comparing candidate versions.

## 11. Production monitoring

Compare predictions with subsequently observed outcomes. Track error, calibration, data freshness, fallback rate, and decision impact. Ensure that labels become available before calculating metrics that depend on them.

## 12. Governance

Review models periodically and after material changes in hardware, providers, workload mix, or market policy. Retire models that no longer meet acceptance criteria.