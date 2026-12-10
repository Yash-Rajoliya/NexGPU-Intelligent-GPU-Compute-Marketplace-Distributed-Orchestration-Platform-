# Dynamic Pricing

## 1. Purpose

Adjust GPU offer prices in response to supply, demand, resource characteristics, and market policy while preserving transparent commercial terms.

Dynamic pricing may use rules, statistical models, or optimization. It must not silently change the price of an already accepted commitment.

## 2. Pricing inputs

Potential inputs include:
- Available and allocatable capacity by GPU class and region
- Current demand, queue depth, and bid activity
- Utilization and reservation commitments
- Provider ask prices and operating costs, where supplied
- Recent market clearing prices
- Forecast demand and supply
- Interruption risk for spot capacity
- Data-transfer and locality costs
- Configured price floors, ceilings, and update limits

Each input must have a defined source, freshness threshold, and unit.

## 3. Pricing models

### Rule-based pricing

Apply documented multipliers or tiers according to utilization, demand, or time window. This is easier to explain and audit.

### Supply-demand model

Adjust prices based on measured scarcity and demand, with bounded changes and smoothing.

### Forecast-informed pricing

Use demand or capacity forecasts to inform future offer prices. Forecasts should influence pricing only within approved bounds and should include model version and confidence.

The chosen model must be documented per market or capacity class.

## 4. Conceptual pricing function

A policy may define:

`candidate_price = base_price × demand_factor × scarcity_factor × reliability_factor`

The result is then constrained by configured floors, ceilings, currency rules, and contractual limits. This is a conceptual model, not a universal pricing formula; factors must be calibrated and must not double-count the same signal.

## 5. Update controls

- Set minimum and maximum prices.
- Limit price movement per update interval.
- Use smoothing or hysteresis to reduce oscillation.
- Apply minimum sample sizes where appropriate.
- Reject invalid, stale, or anomalous inputs.
- Define a fallback price when a model is unavailable.
- Version the model and configuration.

## 6. Market integrity

Pricing logic must not use private tenant data beyond explicitly authorized and governed purposes. Restrict manual overrides, log the reason and actor, and monitor for abnormal price changes or manipulation.

## 7. Accepted offers

Persist an immutable price snapshot when a bid, reservation, or purchase is accepted. Future price updates apply only according to the published terms.

## 8. Evaluation

Measure price volatility, capacity utilization, demand served, provider participation, tenant conversion, revenue or contribution margin where applicable, and fairness across comparable resource classes.

Replay historical data and simulate extreme demand before production rollout. Do not optimize revenue at the expense of safety, contractual commitments, or mandatory eligibility constraints.

## 9. Observability

Record price inputs, model version, candidate price, applied bounds, final price, and rejection or fallback reasons. Provide dashboards for outliers and abrupt price shifts.

## 10. Governance

Document pricing ownership, approval thresholds, rollout procedure, rollback, and audit retention. Financial settlement must use decimal arithmetic and explicit currency and billing units.