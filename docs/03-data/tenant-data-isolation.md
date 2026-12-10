# Tenant Data Isolation

## 1. Purpose

Define how tenant-owned data is separated across APIs, databases, events,
caches, artifacts, and operational tools.

## 2. Security Objective

A tenant must not be able to read, modify, infer, or delete another tenant's
protected data unless an explicit, authorized sharing contract permits it.

Tenant isolation is an end-to-end authorization property. A `tenant_id`
column alone does not provide security.

## 3. Identity and Authorization

- Derive the authenticated principal from verified credentials.
- Resolve tenant membership and permissions through trusted identity data.
- Do not trust a client-supplied `X-Tenant-ID` as authorization.
- If a gateway injects identity headers, prevent clients from spoofing them
  and authenticate gateway-to-service traffic.
- Recheck authorization at service boundaries for sensitive operations.
- Apply provider membership and resource ownership checks independently.

## 4. Database Isolation

For every tenant-scoped query:
- Include the authorized tenant scope in the query predicate.
- Use composite constraints where needed to prevent cross-tenant references.
- Consider PostgreSQL row-level security as defense in depth.
- Use least-privilege database roles.
- Test tenant isolation for reads, updates, deletes, exports, and background jobs.

When using row-level security, ensure connection pooling cannot accidentally
reuse a session with stale tenant context. Define and test transaction-local
context setup and reset behavior.

## 5. Object Storage

Use private buckets or containers. Authorize access through the owning service
and issue short-lived, narrowly scoped upload or download URLs where needed.

Object keys should be opaque and must not be treated as authorization tokens.
Validate tenant ownership of checkpoint and workload artifact references before
issuing storage access.

## 6. Cache Isolation

Include tenant and authorization scope in cache keys when the cached result
is tenant-specific. Prevent shared cache entries from leaking tenant-specific
responses. Define invalidation behavior for membership revocation and resource
deletion.

## 7. Events and Consumers

Include tenant identifiers only where needed by the contract. Consumers must
validate event provenance and tenant scope before updating local projections.
Dead-letter queues and replay tools must have restricted access because they
may contain sensitive metadata.

## 8. Logs, Metrics, and Traces

Do not place secrets or unrestricted tenant content in telemetry. Restrict
access to tenant-identifiable logs, and avoid high-cardinality tenant labels
in shared metrics when they could expose sensitive activity or degrade
monitoring performance.

## 9. Administrative Access

Operator access must be role-based, audited, and limited to legitimate
operational purposes. Support access should be time-bound where practical.
Tenant exports and administrative impersonation, if supported, require explicit
authorization and audit trails.

## 10. Verification

Required test cases include:
- Tenant A cannot retrieve Tenant B's workload by identifier.
- Tenant A cannot mutate Tenant B's workload or checkpoint.
- A guessed object key does not grant artifact access.
- Cache hits cannot return another tenant's data.
- Background workers preserve tenant context.
- Event replay cannot bypass tenant authorization.
- Provider members cannot access unrelated providers' infrastructure.