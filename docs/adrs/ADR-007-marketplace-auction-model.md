
# ADR-007: Explicit Auction Model for Competitive Capacity Allocation

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Marketplace Product and Architecture

## Context

GPU supply may be scarce or time-varying. A marketplace can use bids and explicit allocation rules to determine which eligible demand receives available capacity.

## Decision

Support a documented auction model for workloads or capacity classes that require competitive allocation. Define auction windows, bid eligibility, cancellation rules, tie-breaking, clearing-price semantics, reservation creation, and outcome publication as versioned business rules.

Do not assume that one auction model fits every capacity product.

## Rationale

An explicit auction model makes allocation and price determination auditable. It can provide predictable semantics for competing bids when supply is constrained.

## Alternatives Considered

- **First-come, first-served:** simpler but does not directly express willingness to pay or differentiated allocation policy.
- **Fixed-price allocation:** easier for users but less responsive to changing scarcity.
- **Continuous matching:** may reduce waiting but requires different ordering and fairness semantics.

## Consequences

Positive:
- Explicit, auditable bid and allocation rules.
- Support for scarcity-sensitive capacity allocation.
- Clear outcome records for billing and dispute resolution.

Trade-offs:
- Auction timing and tie-breaking add complexity.
- Concurrent bids and limited supply require transactional consistency.
- Price changes and allocation outcomes must be communicated clearly.
- Auction behavior may require regulatory, commercial, and product review.

## Operational Requirements

- Validate bid eligibility and authorization.
- Make bid submission and auction execution idempotent.
- Define deterministic tie-breaking and pricing rules.
- Prevent double allocation of the same capacity.
- Persist auditable outcomes and reservation references.
- Test boundary-time bids, cancellation, replay, and partial failures.

## Revisit When

Revisit the model if market behavior, user experience, commercial policy, or measured outcomes indicate a better allocation mechanism.
