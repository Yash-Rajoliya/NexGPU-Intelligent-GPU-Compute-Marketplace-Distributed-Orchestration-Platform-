# ADR-035: Platform Observability

- **Status:** Proposed
- **Decision owners:** SRE and Platform Architecture
- **Date:** 2026-10-13

## Context

The platform spans public APIs, independently deployed services, Kafka consumers, provider agents, GPU nodes, schedulers, checkpoint storage, billing pipelines, and prediction workloads. Troubleshooting requires a consistent view of request paths, asynchronous processing, capacity health, and business outcomes.

Unstructured logs alone cannot explain end-to-end latency or distinguish a provider outage from a scheduler, storage, or messaging failure.

## Decision

Adopt a **correlated observability model using structured logs, metrics, distributed traces, and domain events**.

Instrument services and infrastructure using OpenTelemetry-compatible conventions where supported. Export telemetry to approved backends through configurable interfaces rather than coupling business logic to one observability vendor.

## Required telemetry

### Logs
- Structured fields with timestamp, severity, service, environment, and correlation identifiers.
- Clear error classification and actionable context.
- Redaction of secrets, credentials, and sensitive payloads.

### Metrics
- Request rate, error rate, and latency distributions.
- Scheduler decision latency and placement outcomes.
- Capacity availability, reservation conflicts, and allocation efficiency.
- GPU health, provider-agent heartbeat age, and node failures.
- Kafka consumer lag, retry counts, and dead-letter volume.
- Checkpoint creation, validation, restore latency, and failure rate.
- Billing reconciliation discrepancies and event-processing backlog.
- Prediction freshness, evaluation quality, and inference latency.

### Traces
- Trace context across synchronous service calls.
- Correlation between API requests and asynchronous events where propagation is available.
- Span attributes for service operation and bounded resource categories.
- Sampling policies that retain sufficient error and high-latency evidence.

### Domain events and audit records

Use business events to explain meaningful state changes. Use dedicated audit records for security-sensitive actions and administrative decisions. Operational telemetry is not a substitute for a durable audit trail.

## Alerting and SLOs

Alerts must be tied to user impact, error budgets, or actionable infrastructure conditions. Define service-level indicators and objectives for critical workflows, including workload submission, scheduling, execution recovery, checkpoint restoration, and billing correctness.

Avoid alerts that trigger solely on noisy individual events without considering duration, rate, or impact. Every critical alert should have an owner and a linked runbook.

## Cardinality and privacy

Do not use raw tenant IDs, workload IDs, checkpoint IDs, or other unbounded identifiers as metric labels. Use logs and traces for high-cardinality correlation, subject to access and retention controls.

Telemetry collection must follow data-minimization and retention policies. Sensitive values must not be placed in trace baggage or metric labels.

## Alternatives considered

1. **Logs only:** Insufficient for latency distributions and cross-service causality.
2. **Vendor-specific instrumentation throughout business code:** Creates unnecessary coupling.
3. **Correlated logs, metrics, traces, and domain events:** Chosen for operational coverage and portability.

## Consequences

### Positive
- Faster incident diagnosis across service boundaries.
- Better visibility into workload and marketplace outcomes.
- SLO-based alerting supports reliability prioritization.

### Negative
- Telemetry storage and processing incur cost.
- Instrumentation standards require governance.
- High-cardinality and sensitive data need careful control.

## Validation criteria

- Critical user journeys have measurable latency and error indicators.
- Cross-service requests retain correlation context.
- Kafka lag and dead-letter accumulation are monitored.
- Alerts link to actionable runbooks.
- Telemetry access, retention, redaction, and cardinality policies are tested.