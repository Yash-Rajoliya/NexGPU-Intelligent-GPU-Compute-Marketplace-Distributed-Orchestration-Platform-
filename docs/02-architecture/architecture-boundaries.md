
# Architecture Boundaries

## 1. Purpose

Document the boundaries between platform services, infrastructure components, external actors, and trust domains. Boundaries establish responsibility and constrain coupling; they do not automatically provide security or consistency.

## 2. Domain Boundaries

| Boundary | Authoritative responsibility | Other components must not |
|---|---|---|
| Identity | User, provider identity, roles, permissions | Invent or override caller identity |
| Workload | Workload specification and lifecycle | Silently mutate workload state outside its contract |
| Marketplace | Offers, bids, commercial pricing policy | Recalculate commercial decisions without an approved policy |
| Capacity | Accepted inventory and capacity observations | Assume reported capacity is permanently available |
| Scheduler | Scheduling decisions and allocation coordination | Allow conflicting exclusive allocations |
| Checkpoint | Checkpoint metadata and recovery workflows | Treat incomplete artifacts as usable |
| Billing | Usage, charges, invoices, reconciliation | Silently discard or duplicate financial effects |
| Prediction | Forecasts and model evaluation | Override mandatory eligibility or security rules |

These are logical ownership boundaries. Actual ownership must be reflected in code, database schemas, APIs, and event contracts.

## 3. Data Boundaries

- A service writes only to its authoritative domain state.
- Other services consume documented APIs or events.
- Read projections are labeled according to their consistency model.
- Cross-service transactions require an explicit coordination pattern.
- Shared databases must not become an excuse for uncontrolled cross-service writes.

## 4. API Boundaries

Every API must define:
- Authentication and authorization.
- Input and output schemas.
- Ownership checks.
- Error and retry semantics.
- Idempotency for side-effecting operations.
- Rate and payload limits.
- Versioning and deprecation behavior.

Internal network access is not sufficient authorization.

## 5. Event Boundaries

Event producers own their event contracts and publication semantics. Consumers own their processing and deduplication behavior.

An event must not be interpreted as proof that a downstream side effect completed unless the event contract explicitly represents that completed state.

## 6. Trust Boundaries

The architecture distinguishes:
- Untrusted browser input.
- Authenticated public API requests.
- Internal service identities.
- Provider-reported inventory.
- Privileged provider-agent operations.
- Tenant-controlled workload code.
- Platform infrastructure and secrets.
- External cloud and third-party services.

Controls must be applied at each relevant boundary, including identity validation, authorization, schema validation, network restrictions, and audit logging.

## 7. Runtime Boundaries

Kubernetes and Ray integrations are adapters around platform policies. They must not independently bypass tenant ownership, resource reservations, or workload security rules.

Provider agents are privileged host components and must expose only narrowly scoped operations.

## 8. Consistency Boundaries

Strong consistency is required where conflicts can cause duplicate allocation, lost financial state, or unauthorized access. Eventual consistency may be acceptable for dashboards, search projections, and analytics.

Each workflow must define which service is authoritative when states disagree.

## 9. Failure Boundaries

Failures should be contained where possible:
- A prediction outage should not disable basic hard-constraint validation.
- A dashboard outage should not stop existing workload execution.
- A broker outage should trigger durable buffering or controlled failure for dependent workflows.
- A provider outage should invalidate or quarantine uncertain capacity.
- A checkpoint-store outage should prevent the platform from claiming successful checkpoint durability.

## 10. Boundary Change Review

Changes to a boundary require review of:
1. Ownership and source-of-truth impact.
2. API and event compatibility.
3. Security and tenant-isolation impact.
4. Failure and recovery behavior.
5. Observability and operational ownership.
6. Migration and rollback requirements.

Record material changes in an architecture decision record.
