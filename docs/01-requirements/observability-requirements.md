
# Observability Requirements

## 1. Objective

Provide sufficient metrics, logs, traces, audit records, and alerts to operate the Dynamic GPU Cluster & AI Compute Marketplace, investigate failures, measure service objectives, and reconcile workload execution with resource usage.

## 2. Metrics

- **OBS-001 (P0):** Every service shall expose health and readiness information appropriate to its dependencies.
- **OBS-002 (P0):** Critical APIs shall expose request counts, error rates, and latency distributions.
- **OBS-003 (P0):** Asynchronous consumers shall expose processing throughput, failures, retries, and backlog or lag.
- **OBS-004 (P0):** Capacity components shall expose inventory freshness, eligible capacity, reported capacity, and capacity-update failures.
- **OBS-005 (P0):** Scheduling shall expose decision latency, placement outcomes, rejection reasons, and reservation conflicts.
- **OBS-006 (P1):** Runtime integrations should expose workload start, completion, failure, cancellation, and recovery metrics.
- **OBS-007 (P1):** Billing should expose metering delays, reconciliation discrepancies, and failed invoice or settlement workflows.

Metric labels must have bounded cardinality. Do not use arbitrary workload IDs, user IDs, tokens, or unbounded error messages as metric labels.

## 3. Structured Logging

- **OBS-010 (P0):** Application logs shall use structured fields for timestamp, severity, service, environment, and correlation context.
- **OBS-011 (P0):** Errors shall include enough context to investigate the failure without exposing secrets or unnecessary personal data.
- **OBS-012 (P0):** Logs shall not contain passwords, private keys, bearer tokens, or raw secret values.
- **OBS-013 (P1):** Important workload and scheduling transitions should include stable entity identifiers and state-transition context.

## 4. Distributed Tracing

- **OBS-020 (P1):** Critical synchronous requests should propagate trace context across service boundaries.
- **OBS-021 (P1):** Asynchronous events should preserve trace or correlation context when available.
- **OBS-022 (P1):** Trace propagation across process and thread boundaries shall follow the selected instrumentation framework's documented rules.
- **OBS-023 (P1):** Trace sampling shall preserve enough data to investigate critical errors and performance regressions.

## 5. Audit Records

- **OBS-030 (P0):** Privileged actions and security-sensitive changes shall produce auditable records.
- **OBS-031 (P0):** Financial adjustments, pricing changes, reservation changes, and relevant administrative overrides shall identify the actor or service, action, target, timestamp, and outcome.
- **OBS-032 (P0):** Audit records shall be access-controlled and protected against unauthorized modification.
- **OBS-033 (P1):** Audit searches should support investigation by time range, entity, actor, and action type.

Audit records and diagnostic logs have different purposes and retention requirements; one must not be treated as a complete substitute for the other.

## 6. Alerting

Alerts should cover:
- Elevated API error rates and tail latency.
- Loss of readiness for critical services.
- Database connection exhaustion and persistence failures.
- Kafka consumer lag and sustained processing failures.
- Stale capacity reports and unexplained inventory changes.
- Scheduler conflicts or unexpected placement failures.
- Checkpoint failure and prolonged recovery.
- Metering delay and billing reconciliation discrepancies.
- Security violations and suspicious administrative actions.
- Backup failure and unsuccessful recovery exercises.

## 7. Correlation and Context

Use a consistent correlation identifier across requests and asynchronous workflows. Propagate tenant and workload identifiers only where authorized and necessary. Do not use correlation metadata as a replacement for authentication or authorization.

## 8. Verification

Test metric availability, trace propagation, log redaction, audit completeness, alert routing, and dashboards. Confirm that monitoring continues to function during partial outages and that alert thresholds are based on agreed service objectives.
