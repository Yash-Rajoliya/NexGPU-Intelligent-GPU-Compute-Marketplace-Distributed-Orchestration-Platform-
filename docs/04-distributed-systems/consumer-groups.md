# Kafka Consumer Groups

## 1. Purpose

Define how independent service instances distribute partitions and coordinate
message processing.

## 2. Group Identity

Each logical consumer application should have a stable, documented group ID.
Independent projections should generally use separate groups so each can
consume the event stream independently.

Do not share a group ID between unrelated applications merely to reduce
duplicate consumption.

## 3. Parallelism

Within a consumer group, a partition is assigned to at most one active group
member at a time under normal group coordination. Maximum useful parallelism
is constrained by the number of assigned partitions and the consumer's own
processing capacity.

Increasing replica count beyond available partition parallelism may not
increase throughput.

## 4. Offset Commit

Commit offsets only after the processing contract's required durable effects
are complete. If processing and offset commit are not atomic, a crash can
cause replay; handlers must tolerate duplicates.

## 5. Rebalancing

During a rebalance:
- Stop work that is no longer owned.
- Complete or safely abandon in-flight processing.
- Commit only valid completed offsets.
- Reinitialize partition-local state.
- Resume processing under the new assignment.

Long-running checkpoint or external API operations should not block partition
ownership indefinitely. Consider separating work into a durable task workflow.

## 6. Consumer Lag

Track lag by group and partition, oldest event age, processing rate, and
rebalance frequency. Lag is a signal, not a complete measure of user-visible
delay.

## 7. Scaling

Scale consumers based on lag, throughput, partition count, CPU, and downstream
capacity. Adding consumers when PostgreSQL is saturated can make the system
less stable rather than faster.

## 8. Poison Messages

Use bounded retry and dead-letter policies. Ensure one repeatedly failing
message cannot indefinitely block unrelated partitions unless strict ordering
requires that behavior.

## 9. Deployment

Use graceful shutdown, controlled readiness, and appropriate session and
poll intervals. Validate configuration against the supported Kafka client
and broker versions.

## 10. Tests

Test rebalance during processing, restart after database commit, duplicate
delivery, scaling up and down, and downstream outage recovery.