# Circuit Breakers

## 1. Purpose

Prevent repeated calls to an unhealthy dependency from consuming resources
and spreading failures through the platform.

## 2. States

- CLOSED: requests are permitted and outcomes are measured.
- OPEN: calls are rejected quickly or routed to a defined fallback.
- HALF_OPEN: a limited number of probes determine whether recovery occurred.

## 3. Failure Signals

A circuit may react to:
- Connection failures.
- Request timeouts.
- Selected server errors.
- A configured failure ratio over a rolling window.
- Sustained dependency latency above an agreed threshold.

Do not count every business rejection as a dependency failure. For example,
a rejected workload submission is not necessarily evidence that the workload
service is unhealthy.

## 4. Dependency Boundaries

Consider independent breakers for:
- Capacity-service queries.
- Provider-agent RPCs.
- Kubernetes API operations.
- Object-storage operations.
- External model inference.
- Payment or settlement integrations, where applicable.

Separate breakers where dependencies have independent failure modes. Avoid
creating a breaker for every individual request without a clear operational
reason.

## 5. Fallback Behavior

Fallbacks must preserve correctness:
- A stale capacity snapshot may support candidate discovery but not final
  reservation.
- Prediction failure may trigger a documented deterministic pricing or
  scheduling policy.
- A failed dashboard query may return a degraded response.
- A checkpoint artifact failure must not mark a checkpoint restorable.
- A billing dependency failure must not silently discard usage evidence.

If no safe fallback exists, fail closed and expose a clear error.

## 6. Configuration

Define:
- Failure threshold and sampling window.
- Minimum request volume before evaluation.
- Open-state duration.
- Half-open probe limit.
- Success criteria for closing the breaker.
- Metrics and operator controls.

Tune thresholds using observed latency and failure patterns.

## 7. Interaction with Retries

Do not retry aggressively while a breaker is open. When half-open, keep
probe volume bounded. Coordinate breaker behavior with retry budgets so
retries do not defeat failure isolation.

## 8. Observability

Expose state transitions, rejected calls, probe results, failure ratios,
and time spent open. Avoid high-cardinality metrics.

## 9. Testing

Simulate dependency timeouts, partial failures, sustained errors, and recovery.
Verify that the breaker opens, limits probes, and returns to normal operation
without causing a retry storm.