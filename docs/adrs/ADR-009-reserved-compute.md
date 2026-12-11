
# ADR-009: Reserved Compute for Predictable Capacity Access

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Marketplace Product and Capacity Planning

## Context

Some users need predictable GPU capacity for planned training runs, production inference, or recurring workloads. Unreserved capacity alone may not provide the required availability or scheduling priority.

## Decision

Support reserved compute as a distinct capacity commitment with explicit scope, duration, eligible GPU class, region, cancellation, release, and billing rules.

A reservation is a commercial or capacity commitment, not proof that a GPU is currently healthy. Scheduler eligibility and health checks still apply.

## Rationale

Reservations enable capacity planning and predictable access for qualifying users while making commitments visible to supply planning.

## Alternatives Considered

- **On-demand only:** simpler, but offers fewer predictable capacity guarantees.
- **Spot-only allocation:** unsuitable for workloads requiring stronger continuity.
- **Implicit priority without reservation records:** harder to audit and reconcile against provider supply.

## Consequences

Positive:
- Clearer capacity commitments and user expectations.
- Better demand visibility for provider and regional planning.
- A basis for reservation-specific pricing and reporting.

Trade-offs:
- Unused reservations may reduce flexible capacity.
- Reservation conflicts and provider failures require explicit handling.
- Billing and cancellation semantics add complexity.

## Operational Requirements

- Define reservation state transitions and ownership.
- Validate available supply before creating commitments.
- Prevent conflicting reservations.
- Reconcile provider loss and unavailable capacity.
- Distinguish reserved, allocated, released, and billable states.
- Audit reservation changes and settlement.
- Test expiration, cancellation, renewal, and partial failure.

## Revisit When

Revisit reservation semantics as commercial products, provider agreements, or measured utilization patterns evolve.
