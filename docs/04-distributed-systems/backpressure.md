# Backpressure

## 1. Purpose

Prevent incoming work from exceeding the rate at which services, consumers,
or provider infrastructure can safely process it.

## 2. Overload Sources

- Workload submission bursts.
- Kafka producer spikes.
- Consumer lag.
- Provider heartbeat or telemetry bursts.
- Checkpoint upload backlogs.
- Scheduler candidate evaluation.
- Prediction jobs competing for compute.
- Slow databases or external dependencies.

## 3. Admission Control

At service boundaries, validate capacity and apply bounded admission limits.
Return a documented overload response or persist work for asynchronous
processing when the API contract permits it.

Do not accept unlimited work into memory.

## 4. Queue Management

Queues must have:
- A capacity or lag budget.
- A maximum message size.
- A documented overflow policy.
- Metrics for depth, age, and processing rate.
- A retry and dead-letter policy.
- A recovery plan for sustained consumer lag.

A durable queue can absorb a burst but cannot solve a permanently insufficient
processing rate.

## 5. Kafka Consumers

Pause or reduce consumption when downstream dependencies are saturated,
subject to consumer-group and partition ownership behavior.

Avoid committing offsets before required durable processing completes.
Bound any in-memory batch so a rebalance or restart does not lose uncommitted
work.

## 6. Load Shedding

When overloaded, reject or defer lower-priority work according to an explicit
policy. Preserve security checks and required accounting even under pressure.

Potential policies include:
- Rejecting excess interactive requests.
- Delaying optional forecasts.
- Sampling noncritical telemetry.
- Limiting repeated expensive scheduling attempts.
- Deferring nonurgent artifact cleanup.

Do not silently drop financial evidence, committed state transitions, or
security audit records.

## 7. Fairness and Quotas

Use tenant quotas, weighted queues, priorities, or token buckets where
appropriate. Prevent low-priority traffic from starving recovery and control
operations.

## 8. Recovery

Reduce admission when lag rises and restore normal rates gradually after
the dependency recovers. Sudden unrestricted reopening can recreate overload.

## 9. Observability

Measure queue depth, oldest-message age, consumer lag, admission rejections,
worker utilization, throughput, and downstream latency.

## 10. Validation

Test sustained overload, bursts, slow consumers, unavailable databases,
large messages, and recovery. Verify that memory remains bounded and the
system converges after load decreases.