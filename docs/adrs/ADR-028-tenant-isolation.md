# ADR-028: Tenant Isolation

- **Status:** Proposed
- **Decision owners:** Identity, Data Platform, and Security
- **Date:** 2026-10-13

## Context

The marketplace serves multiple tenants whose workloads, capacity reservations, bids, usage records, checkpoints, and billing data must remain isolated. A missed tenant filter or a trusted client-supplied tenant identifier can expose another tenant's data or permit unauthorized actions.

## Decision

Use **server-enforced tenant isolation across every service and data store**.

Tenant identity must be derived from authenticated identity and validated authorization context. A tenant identifier supplied in a request header or payload is a selector, not proof of authority.

Services must enforce tenant ownership at the business and data-access boundaries. Database access patterns should make tenant scope explicit, and sensitive operations must verify resource ownership before reading or mutating data.

## Required controls

- Authenticate users and service identities.
- Resolve tenant membership and permissions from trusted server-side context.
- Scope workload, checkpoint, reservation, bid, usage, and billing queries to authorized tenants.
- Enforce ownership checks on resource IDs to prevent insecure direct object reference.
- Include tenant context in audit records and relevant tracing metadata without leaking secrets.
- Use tenant-scoped storage access and object-key authorization.
- Apply quotas and rate limits by tenant where appropriate.
- Test cross-tenant reads, writes, deletes, and indirect access paths.

## Alternatives considered

1. **Client-controlled tenant headers:** Rejected as an authorization mechanism.
2. **Separate database for every tenant:** Strong physical separation but adds substantial operational cost.
3. **Shared services with enforced tenant context:** Chosen as the baseline, with stronger physical isolation available for higher-assurance tenants.

## Data architecture

Shared relational tables must use explicit tenant ownership and appropriate constraints or row-level security where supported and operationally validated. Row-level security is an additional safeguard, not a substitute for application authorization.

Background jobs and event consumers must preserve and validate tenant context. System-level jobs require explicit, audited service privileges.

## Consequences

### Positive
- Shared infrastructure can support many tenants.
- Tenant ownership is enforced consistently.
- Higher-isolation tiers can be added where required.

### Negative
- Every query, event handler, and storage operation must preserve tenant context.
- Missing checks can have high impact, requiring continuous testing.
- Tenant-aware indexing and operational analytics require careful design.

## Validation criteria

- Automated tests cover cross-tenant access attempts for every resource family.
- Tenant identity cannot be overridden by untrusted headers.
- Background workers enforce the same ownership rules as public APIs.
- Audit records identify the authorized tenant context for sensitive operations.