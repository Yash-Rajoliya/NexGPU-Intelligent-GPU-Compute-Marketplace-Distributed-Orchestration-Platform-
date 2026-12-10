# Retries and Backoff

## 1. Purpose

Define safe retry behavior for transient failures across service APIs,
Kafka consumers, provider agents, runtimes, and storage integrations.

## 2. Retry Eligibility

Retry only when:
- The failure is plausibly transient.
- The operation is idempotent or can be safely reconciled.
- The remaining deadline permits another attempt.
- The retry budget has not been exhausted.
- The dependency is not being overwhelmed by retry traffic.

Examples of potentially transient failures include connection resets,
temporary throttling, selected server errors, and short-lived leader changes.

Validation failures, authorization failures, malformed requests, and most
business-rule rejections should not be retried unchanged.

## 3. Exponential Backoff

A common policy is:

    delay = min(max_delay, base_delay * 2^attempt)

Apply randomized jitter to avoid synchronized retry storms. A full-jitter
variant samples the delay from zero to the calculated upper bound.

Choose base delay, maximum delay, attempt count, and total elapsed time for
each dependency based on its latency and recovery characteristics.

## 4. Retry Budgets

Bound retries by both attempts and elapsed time. Retry budgets may be scoped
per request, dependency, worker pool, or service.

Do not multiply retry loops at every layer without considering the combined
attempt count. An API retrying three times, a service retrying three times,
and a client retrying three times can produce far more downstream requests
than expected.

## 5. Deadline Propagation

Each retry consumes the original request's deadline. Do not reset the timeout
to a fresh full budget on every attempt.

If the deadline has expired, stop attempting the synchronous operation and
return or persist a retryable outcome according to the API contract.

## 6. Retry Ownership

Assign one primary retry owner where possible:
- API clients retry safe request failures within a documented limit.
- Kafka consumers retry transient processing failures.
- Workflow engines retry durable asynchronous steps.
- Provider agents retry connectivity using bounded schedules.
- Billing reconciliation retries missing or ambiguous usage safely.

## 7. Side Effects

Before retrying an operation that may have completed remotely, use its
idempotency key or query authoritative state. A timeout after dispatch does
not prove that the workload was not started.

## 8. Backoff Reset

Reset exponential backoff only after a meaningful successful interaction
or according to the component's explicit policy. Avoid rapid reset loops
that repeatedly overload a recovering dependency.

## 9. Observability

Record retry attempts, failure class, delay, elapsed time, and final outcome.
Use bounded labels rather than raw request or tenant identifiers.

## 10. Testing

Test repeated transient failure, permanent failure, deadline exhaustion,
jitter behavior, duplicate side effects, and recovery while retries are active.