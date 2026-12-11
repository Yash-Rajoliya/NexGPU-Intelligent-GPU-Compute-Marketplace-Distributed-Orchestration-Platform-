
# ADR-010: Policy-Constrained Dynamic Pricing

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Marketplace Product, Finance, and Architecture

## Context

GPU supply and demand vary by hardware class, region, time, and workload constraints. Static prices may not reflect scarcity or changing provider costs.

## Decision

Support dynamic pricing only through an explicit, versioned pricing policy. Pricing inputs may include eligible supply, demand forecasts, utilization, reservation commitments, provider offers, and approved commercial constraints.

All calculated prices must pass policy validation before publication. Prediction outputs may inform prices but must not bypass hard price limits, contract terms, authorization, or audit requirements.

## Rationale

Policy-constrained dynamic pricing can better reflect changing market conditions while retaining traceability and control.

## Alternatives Considered

- **Fixed pricing:** simpler and more predictable but less responsive to scarcity.
- **Pure auction pricing:** useful for certain allocation products but not necessarily suitable for all offerings.
- **Unconstrained automated pricing:** responsive but carries unacceptable governance and stability risks without controls.

## Consequences

Positive:
- Pricing can reflect changes in supply and demand.
- Forecasts can support capacity and pricing decisions.
- Policy versions provide a basis for audit and analysis.

Trade-offs:
- Incorrect forecasts can produce poor price decisions.
- Rapid adjustments can create price volatility.
- Commercial and fairness concerns require review.
- Pricing state must remain consistent with reservations and settlement.

## Operational Requirements

- Version pricing policies and model inputs.
- Apply configured floors, ceilings, and change-rate limits where required.
- Record price calculations, source inputs, and approval context.
- Monitor volatility, prediction error, and market outcomes.
- Provide deterministic fallback behavior when prediction is unavailable.
- Test boundary conditions and replay.
- Reconcile advertised prices with accepted transactions and billing.

## Revisit When

Revisit after sufficient marketplace evidence is available or when business, legal, or commercial requirements change.
