
# Service Architecture

## 1. Purpose

Define domain ownership, communication responsibilities, and consistency boundaries for platform services.

## 2. Service Responsibilities

### API gateway

Routes public traffic and applies cross-cutting API controls. It must not be the only component enforcing ownership and authorization.

### Identity service

Owns user and provider identity records, role and permission management, and relevant authentication workflows.

### Workload service

Owns workload definitions, admission results where assigned, lifecycle metadata, tenant-facing status, and workload-related commands.

### Marketplace service

Owns offers, bids, pricing policy, and marketplace decisions. Its contract with the scheduler must clarify whether it owns commercial reservations, while the scheduler owns resource allocation coordination.

### Capacity service

Owns accepted provider inventory, capacity observations, health metadata, and freshness indicators. It reports eligibility inputs; it does not unilaterally guarantee future resource availability.

### Scheduler service

Owns scheduling decisions, candidate evaluation, and allocation coordination. It must validate capacity and use concurrency-safe reservation semantics.

### Checkpoint service

Owns checkpoint metadata, compatibility information, lifecycle, and recovery workflow state. Large checkpoint contents are stored in object storage rather than ordinary relational rows.

### Billing service

Owns usage evidence, charge calculation, invoice state, reconciliation, and settlement records.

### Prediction service

Owns forecast generation, model versions, evaluation data, and prediction outputs. Predictions inform decisions but must not override hard allocation or security constraints.

## 3. Service Contracts

Every service contract should define:
- API operations and authentication requirements.
- Request validation and error model.
- Data ownership and persistence rules.
- Idempotency behavior.
- Timeouts and retry policy.
- Event publication and consumption.
- Versioning and compatibility.
- Metrics, logs, and audit expectations.

## 4. Synchronous Communication

Use synchronous calls for operations that need a bounded immediate result, such as validation or retrieval. Avoid long chains of synchronous dependencies in latency-critical paths.

Define deadlines and propagate them across calls. If an operation may outlive the caller's request, persist a workflow and return a traceable operation or workload identifier.

## 5. Asynchronous Communication

Kafka events can decouple workload transitions, capacity updates, checkpoint completion, and billing workflows.

Events are notifications or commands according to their schema; they do not automatically make the producer's transaction atomic with the broker. Where durable state and event publication must agree, use a transactional outbox or another explicitly justified reliability pattern.

## 6. Data Ownership

Services should write only to their owned authoritative tables. Cross-service reads should use APIs, events, or documented read projections.

A consumer projection may be eventually consistent. Operations requiring allocation or billing correctness must reconcile against the appropriate authoritative state.

## 7. Failure Isolation

- Apply bounded timeouts and concurrency limits.
- Avoid unbounded retry loops.
- Use circuit breakers where repeated dependency failure can cause cascading overload.
- Route poison messages to a controlled dead-letter workflow.
- Make replay and reconciliation procedures explicit.
- Ensure one service's analytics workload cannot exhaust resources required by critical allocation paths.

## 8. Security

Use authenticated service identities and narrowly scoped permissions. Treat forwarded identity headers as trusted only when inserted or cryptographically protected by a defined trust boundary.

## 9. Deployment and Evolution

Services may be deployed independently only when API, event, schema, and migration compatibility permit it. Prefer expand-and-contract database changes and backward-compatible event evolution.

## 10. Validation

Test service contracts, cross-service authorization, duplicate events, consumer restarts, database failures, concurrent reservations, and end-to-end state reconciliation.
