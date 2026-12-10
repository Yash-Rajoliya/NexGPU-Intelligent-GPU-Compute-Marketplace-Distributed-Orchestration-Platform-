# Consistency Model

## 1. Purpose

Define where the marketplace requires strong consistency and where
eventual consistency is acceptable.

## 2. Consistency Categories

### Strong local consistency

Use a local database transaction and constraints for invariants that must
hold within one owning service.

Examples:
- Unique workload submission key within its tenant scope.
- A ledger transaction and its entries.
- An invoice total and its persisted line items.
- A state transition that requires a version check.

### Eventual consistency

Use events and projections where temporary divergence is acceptable and
the system can converge through retries or reconciliation.

Examples:
- Marketplace listing projections derived from capacity updates.
- Console dashboards reflecting workload transitions.
- Prediction-service features derived from historical market events.
- Search indexes derived from authoritative records.

### Bounded staleness

Some reads may be stale within an explicit freshness budget.

Examples:
- GPU utilization displayed in a console.
- Historical market charts.
- Capacity summaries used to pre-filter scheduler candidates.

A stale summary must never replace the final allocation or reservation check.

## 3. Authority Rules

Each domain has one authoritative owner. Consumers may build projections,
but a projection does not become authoritative merely because it is faster
to query.

For example:
- Capacity service owns inventory observations.
- Scheduler owns placement decisions and reservation state, according to
  the defined allocation contract.
- Billing owns posted usage and ledger records.
- Checkpoint service owns checkpoint metadata.

## 4. Cross-Service Workflows

A cross-service workflow should use explicit states, such as:

`REQUESTED -> VALIDATING -> RESERVED -> EXECUTING -> COMPLETED`

Intermediate states must have timeout and recovery behavior. If a downstream
operation fails after an upstream commit, the workflow must retry, compensate,
or reconcile rather than silently assume atomic rollback.

## 5. Versioning

Use entity versions, event sequence numbers, or equivalent monotonic
generations to detect stale updates. Reject transitions that would overwrite
a newer authoritative state.

## 6. Read-Your-Writes

Where a user expects immediate confirmation, return the committed result from
the owning service or provide a version token that allows subsequent reads to
wait for or identify that version.

Do not promise read-your-writes behavior from an asynchronously updated
projection unless the implementation explicitly supports it.

## 7. Conflict Resolution

Do not resolve conflicts by blindly choosing the latest wall-clock timestamp.
Clock skew and delayed delivery can make timestamps misleading.

Prefer aggregate versions, compare-and-set operations, authoritative state
transitions, or a documented domain-specific resolution rule.

## 8. Validation

Test:
- Duplicate and out-of-order events.
- Stale projection reads.
- Concurrent reservations.
- Service restarts between state change and event publication.
- Recovery from partially completed workflows.
- Reconciliation after downstream outages.