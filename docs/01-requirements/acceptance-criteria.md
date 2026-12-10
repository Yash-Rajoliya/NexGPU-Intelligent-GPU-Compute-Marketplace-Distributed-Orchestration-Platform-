
# Acceptance Criteria

## 1. Purpose

Define release acceptance criteria for the Dynamic GPU Cluster & AI Compute Marketplace. Criteria apply to the implemented system and must be supported by test results or other recorded evidence.

## 2. Identity and Tenant Isolation

- [ ] Unauthenticated requests to protected endpoints are rejected.
- [ ] Authenticated users cannot access another tenant's workloads by changing resource identifiers.
- [ ] Tenant ownership is verified in API handlers and background processing.
- [ ] Provider users cannot administer resources belonging to unrelated providers.
- [ ] Privileged actions produce audit records.
- [ ] Tokens and secrets are absent from ordinary application logs.

**Evidence:** authorization tests, cross-tenant negative tests, audit inspection, and log-redaction tests.

## 3. Provider Enrollment and Capacity

- [ ] An authorized provider can register and submit cluster metadata.
- [ ] Inventory records identify the relevant provider, cluster, node, and GPU.
- [ ] Stale or malformed capacity reports are detected and handled according to policy.
- [ ] Capacity reported by a provider is distinguished from capacity eligible for allocation.
- [ ] Provider disconnection does not silently preserve capacity as indefinitely healthy.
- [ ] Conflicting inventory updates have deterministic handling.

**Evidence:** API tests, inventory consistency tests, stale-data tests, and provider-disconnection exercises.

## 4. Workload Submission and Lifecycle

- [ ] Invalid workload requests are rejected with documented error responses.
- [ ] Valid requests create a traceable workload record.
- [ ] Lifecycle transitions follow documented state-machine rules.
- [ ] Unauthorized cancellation and status queries are rejected.
- [ ] Duplicate submissions with the same idempotency identity do not create unintended duplicate effects.
- [ ] Failure, timeout, cancellation, and completion are distinguishable.

**Evidence:** API contract tests, state-transition tests, authorization tests, and idempotency tests.

## 5. Scheduling and Reservation

- [ ] Ineligible GPU resources are rejected for incompatible workloads.
- [ ] Concurrent scheduling requests cannot claim the same exclusive capacity.
- [ ] A failed reservation leaves no unintended partial allocation.
- [ ] Scheduling decisions record relevant constraints and outcomes.
- [ ] Scheduler restart or retry does not silently lose authoritative allocation state.
- [ ] Capacity freshness is checked according to policy.

**Evidence:** concurrency tests, failure-injection tests, reservation reconciliation, and scheduler integration tests.

## 6. Execution and Recovery

- [ ] Runtime commands are scoped to an authorized workload and allocation.
- [ ] Execution state can be correlated with the workload record.
- [ ] Checkpoint completion is not reported until required persistence succeeds.
- [ ] Recovery validates checkpoint compatibility and destination capacity.
- [ ] Failed recovery is observable and produces a defined state.
- [ ] Unsupported workloads are not represented as successfully checkpointed or migrated.

**Evidence:** runtime contract tests, checkpoint integrity tests, recovery tests, and negative compatibility tests.

## 7. Billing and Settlement

- [ ] Usage records include relevant workload, tenant, provider, time, and provenance information.
- [ ] Pricing rules are versioned or otherwise identifiable.
- [ ] Duplicate usage events do not cause unintended duplicate charges.
- [ ] Billing adjustments are authorized and auditable.
- [ ] Missing or inconsistent usage data is surfaced for reconciliation.
- [ ] Recalculation and recovery do not silently rewrite financial history.

**Evidence:** billing calculation tests, event replay tests, reconciliation reports, and audit review.

## 8. Observability and Reliability

- [ ] Critical services expose health and readiness endpoints.
- [ ] Critical API latency and error rates are measurable.
- [ ] Asynchronous consumer lag and failures are observable.
- [ ] Cross-service requests and events can be correlated.
- [ ] Backup restoration is exercised in a controlled environment.
- [ ] Incident and recovery procedures have identifiable owners.

**Evidence:** monitoring checks, trace inspection, alert exercises, and restore-drill reports.

## 9. Performance

- [ ] Critical APIs have agreed latency targets and reproducible tests.
- [ ] Scheduling benchmarks specify candidate-set size and resource constraints.
- [ ] Load tests record throughput, tail latency, errors, and resource utilization.
- [ ] Saturation and recovery behavior are evaluated.
- [ ] Benchmark results identify the tested build and environment.

**Evidence:** versioned benchmark reports and test artifacts.

## 10. Release Gate

A release is acceptable only when:
1. All applicable P0 criteria pass.
2. No unresolved critical security or data-integrity issue remains without formally approved handling.
3. Required P1 exceptions are documented with an owner and plan.
4. Test evidence corresponds to the candidate release.
5. Operational dashboards, alert routes, backup procedures, and rollback instructions are available.
6. Release approval is recorded.

Unchecked criteria mean verification is pending; they must not be interpreted as passed.
