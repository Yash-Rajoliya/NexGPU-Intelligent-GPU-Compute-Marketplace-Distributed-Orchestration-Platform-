
# Architecture Principles

## 1. Purpose

These principles guide architecture decisions, implementation reviews, operational procedures, and changes to the Dynamic GPU Cluster & AI Compute Marketplace.

## 2. Principles

### AP-001 — Explicit ownership

Every domain entity, state transition, event, and API contract must have a named owner. Other services may maintain projections but must not independently mutate another service's authoritative state.

### AP-002 — Correctness before placement throughput

GPU allocation must preserve resource and commercial constraints under concurrent requests. A faster scheduling decision is not acceptable if it can over-allocate a GPU or violate tenant policy.

### AP-003 — Durable state before acknowledgment

Operations that promise durable acceptance must persist sufficient state before acknowledging success. For workflows involving external side effects, record the intent and define recovery behavior.

### AP-004 — At-least-once tolerance

Assume asynchronous delivery may be duplicated or retried. Consumers must be idempotent or use equivalent deduplication and state-transition safeguards.

### AP-005 — Explicit consistency

Document whether each read requires strong consistency, bounded staleness, or eventual consistency. Use authoritative reads or concurrency controls where stale state could cause unsafe allocation or financial errors.

### AP-006 — Least privilege

Users, services, providers, operators, and workloads receive only the permissions necessary for their responsibilities. Network reachability alone does not establish trust.

### AP-007 — Treat external inputs as untrusted

Validate provider telemetry, workload specifications, container images, runtime callbacks, and externally supplied event payloads. A provider-reported healthy GPU is not automatically trusted or eligible.

### AP-008 — Capability-based execution

Checkpointing, migration, gang scheduling, topology-aware placement, and specialized GPU allocation require declared and verified capabilities. Unsupported operations must fail explicitly.

### AP-009 — Observable state transitions

Critical state changes must have traceable outcomes, timestamps, correlation context, and actionable failure reasons.

### AP-010 — Bounded resource consumption

Set limits for request size, candidate evaluation, event processing, retries, timeouts, checkpoint size, concurrency, and retained data.

### AP-011 — Recoverability by design

Define restart, replay, reconciliation, backup, and restoration behavior for durable workflows. Do not depend exclusively on in-memory state for authoritative allocations or financial records.

### AP-012 — Independent scaling with explicit coordination

Scale services independently only when their state ownership and consistency model support it. Scheduler replicas must coordinate access to shared capacity safely.

### AP-013 — Secure failure behavior

When identity, authorization, capacity freshness, or reservation correctness cannot be established, reject or pause the affected operation rather than guessing.

### AP-014 — Reversible change where practical

Prefer versioned contracts, backward-compatible schema evolution, staged deployment, and rollback procedures. Irreversible data migrations require a separately reviewed recovery plan.

### AP-015 — Evidence-based performance

Performance targets are verified through reproducible tests and operational measurements. Design estimates are not production results.

## 3. Applying the Principles

Architecture reviews should record:
- The affected principles.
- The decision and its alternatives.
- Consistency and failure semantics.
- Security and privacy implications.
- Migration and rollback strategy.
- Tests and evidence required for approval.

## 4. Exceptions

Exceptions must have an owner, justification, risk assessment, compensating controls, expiration or review date, and approval from the relevant stakeholders.

## 5. Relationship to ADRs

Material or long-lived architectural choices should be recorded in `docs/adrs/`. These principles guide decisions but do not replace decision-specific rationale and consequences.
