# Bulkheads

## 1. Purpose

Isolate resource consumption so that failure or overload in one operation
does not exhaust the resources required by unrelated operations.

## 2. Isolation Boundaries

Potential bulkheads include:
- Separate thread or task pools for API and background work.
- Separate connection pools for critical database paths.
- Bounded worker pools for checkpoint processing.
- Independent queues for scheduling and billing.
- Per-dependency concurrency limits.
- Per-tenant admission limits.
- Separate provider-agent command concurrency from telemetry collection.

## 3. Resource Budgets

Define explicit limits for:
- Concurrent requests.
- Worker count.
- Queue capacity.
- Database connections.
- In-flight object-storage transfers.
- Provider RPCs.
- Memory-intensive checkpoint operations.
- Expensive prediction requests.

A concurrency limit should account for downstream capacity rather than only
the resources available to the caller.

## 4. Critical Workloads

Avoid allowing optional analytics, dashboards, or model inference to consume
all connections or worker threads needed for workload control and billing.

The exact criticality order must be defined by service owners and reflected
in resource allocation and overload policy.

## 5. Tenant Fairness

Use per-tenant quotas or weighted admission when one tenant could monopolize
shared capacity. Ensure fairness controls do not bypass contractual priorities
or security constraints.

## 6. Failure Isolation

If a provider or region becomes slow, isolate its calls and queue. Do not
allow blocked provider RPCs to occupy all scheduler workers.

If checkpoint transfers are saturating storage bandwidth, limit their
concurrency while preserving enough capacity for recovery-critical operations.

## 7. Configuration and Metrics

Track active and rejected work, queue wait time, pool saturation, connection
usage, and per-dependency latency. Alert before a resource pool reaches a
state where new work cannot make progress.

## 8. Validation

Load-test slow dependencies, large checkpoints, noisy tenants, and uneven
provider response times. Confirm that healthy operations continue while an
isolated pool is saturated.