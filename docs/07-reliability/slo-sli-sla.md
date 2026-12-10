# SLI, SLO, and SLA

## 1. Purpose

Define the measurement and commitment framework for reliability across DGCM.

## 2. Definitions

- **Service-level indicator (SLI):** a measured value representing service behavior.
- **Service-level objective (SLO):** a target for an SLI over a defined measurement window.
- **Service-level agreement (SLA):** an external commitment that may define exclusions, remedies, and contractual responsibilities.

An SLO is an engineering objective; it is not automatically a customer guarantee.

## 3. Candidate SLIs

| Capability | Candidate SLI |
|---|---|
| Public API | Successful eligible requests divided by eligible requests |
| API latency | Percentage of eligible requests completed within the latency threshold |
| Workload submission | Percentage of valid submissions durably accepted |
| Scheduling | Percentage of eligible workloads receiving a valid placement decision within the target window |
| Capacity discovery | Percentage of queries returning sufficiently fresh inventory |
| Checkpoint service | Successful checkpoint operations divided by eligible attempts |
| Billing | Percentage of completed usage records reconciled without unexplained discrepancy |
| Control-plane recovery | Time required to restore required service capabilities |

Each SLI must specify its measurement source, denominator, exclusions, aggregation interval, and handling of missing telemetry.

## 4. SLO selection

Choose targets according to business impact, user expectations, architecture, and achievable operational capability. Avoid selecting a target before establishing a trustworthy measurement pipeline and baseline.

For each SLO, document:

- Owner.
- Measurement window.
- Target and threshold.
- Data source.
- Alert thresholds.
- Error-budget policy.
- Known limitations.
- Review cadence.

## 5. Illustrative targets

The following values are examples for planning, not existing DGCM commitments:

| SLI | Illustrative target |
|---|---:|
| Public API availability | 99.9% monthly |
| Workload submission availability | 99.9% monthly |
| Internal scheduling API availability | 99.5% monthly |
| API latency objective | 99% under a defined endpoint-specific threshold |
| Billing reconciliation completeness | 100% of accepted usage records accounted for |

Latency thresholds must be set separately for each operation; GPU execution time should not be confused with API latency.

## 6. Error budgets

For an availability SLO, the error budget is the permitted failure fraction over the measurement window.

For example, a 99.9% objective permits 0.1% unavailability or eligible failed requests, depending on the SLI definition.

When error-budget consumption exceeds the approved threshold, consider pausing risky changes, prioritizing reliability work, reducing rollout size, and increasing operational review.

## 7. SLA considerations

An external SLA must define covered services, measurement methodology, exclusions, customer responsibilities, support procedures, and remedies. Legal and business owners should approve contractual terms.

Do not advertise an illustrative engineering target as an SLA.

## 8. Alerting

Use fast burn-rate alerts for rapidly deteriorating service and slower burn-rate alerts for sustained reliability erosion. Alert on user-impacting symptoms as well as dependency failures.

## 9. Validation criteria

- SLI calculations are reproducible.
- Measurement gaps are visible.
- SLOs have accountable owners.
- Error-budget actions are documented.
- Customer-facing SLA terms match actual service capabilities.