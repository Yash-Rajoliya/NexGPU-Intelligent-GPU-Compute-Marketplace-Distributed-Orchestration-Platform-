# Timeout Budget

## 1. Purpose

Ensure requests terminate within a known deadline and that downstream calls
do not outlive the caller's useful work.

## 2. Timeout Types

- Connection timeout: maximum time to establish a connection.
- Request timeout: maximum duration of an individual request.
- Operation deadline: total time allowed for the logical operation.
- Idle timeout: maximum period without progress.
- Workflow timeout: maximum duration of a durable multi-step operation.

These are different controls and should not be conflated.

## 3. Budget Propagation

The gateway establishes or validates a request deadline. Each service
allocates part of the remaining budget to downstream work and leaves time
for local processing and response serialization.

For a synchronous call:

    remaining_budget =
        operation_deadline - current_time

The next timeout must not exceed the remaining budget. In practice, use
monotonic elapsed-time measurements inside a process to avoid wall-clock
adjustments affecting local timeout calculations.

## 4. Budget Allocation

A request budget should account for:
- Authentication and authorization.
- Local database work.
- Downstream service calls.
- Serialization and network transit.
- Limited retry attempts.
- Response construction.

Do not assign every downstream call the entire gateway timeout.

## 5. Asynchronous Operations

Long-running workload execution, checkpoint capture, and regional recovery
should generally be represented as durable workflows rather than held open
inside a synchronous HTTP request.

Return an operation or workload identifier and expose a status endpoint or
event-driven completion contract.

## 6. Timeout Semantics

A timeout means the caller stopped waiting. It does not establish whether
the remote side committed a state change.

After a timeout:
1. Reuse the operation's idempotency key.
2. Query authoritative state where appropriate.
3. Retry only if safe and within the remaining budget.
4. Otherwise record an ambiguous outcome for reconciliation.

## 7. Cancellation

Propagate cancellation where supported. Cancellation requests should be
idempotent and should distinguish:
- Cancellation accepted.
- Cancellation in progress.
- Cancellation completed.
- Cancellation rejected because execution is already terminal.

## 8. Configuration

Document timeouts per dependency and operation. Avoid unbounded HTTP calls,
database waits, Kafka polling, agent commands, or object-storage transfers.

## 9. Monitoring

Measure deadline exhaustion, downstream timeout rate, time spent by dependency,
and operations completing after the caller's deadline.

Alert on changes that cause timeout cascades or repeated ambiguous outcomes.