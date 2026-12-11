
# Auction Latency

## 1. Purpose

Define latency measurements for DGCM auction and bid-processing operations.

## 2. Timing Boundaries

Track:

- Bid request received.
- Bid validated and durably accepted.
- Auction window closed.
- Eligible bids loaded.
- Clearing/matching calculation started and completed.
- Outcome committed.
- Reservation or allocation created.
- Outcome event published.
- Result made visible to relevant clients.

Distinguish synchronous bid API latency from end-to-end auction completion time.

## 3. Key Metrics

- Bid submission p50/p95/p99 latency.
- Bid acceptance/rejection rate.
- Bids evaluated per second.
- Auction evaluation duration.
- Time from auction close to committed outcome.
- Outcome publication and visibility delay.
- Database lock waits and transaction retries.
- Kafka lag and dead-letter volume.
- Duplicate processing and idempotency conflicts.

## 4. Latency Drivers

Bid volume, hot listings, auction-window boundaries, tie-breaking logic, pricing calculations, database contention, event ordering, and downstream reservation creation can affect latency.

## 5. Benchmark Scenarios

Test low and high bid volume, many bidders competing for limited capacity, concurrent auctions, cancellation near a closing boundary, stale capacity, dependency slowdown, and replay after consumer interruption.

## 6. Correctness Requirements

Auction processing must preserve the documented eligibility rules, ordering and tie-breaking semantics, pricing policy, reservation correctness, and idempotency. Do not trade correctness for a faster result.

## 7. Optimization

Profile database queries and transactions, candidate selection, data loading, serialization, and event publication. Consider partitioning work by auction or listing only where it preserves domain invariants.

## 8. Reporting

Report API latency and auction completion latency separately, together with successful throughput, error rate, transaction behavior, and correctness-validation results.
