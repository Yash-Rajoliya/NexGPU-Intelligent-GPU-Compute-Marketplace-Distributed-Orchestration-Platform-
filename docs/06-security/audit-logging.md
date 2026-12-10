# Audit Logging

## 1. Purpose

Define the security audit trail required to reconstruct important actions across identity, marketplace, scheduling, provider operations, checkpoints, and billing.

## 2. Events to audit

At minimum, record:

- Authentication successes, failures, and suspicious attempts.
- Authorization denials and privileged actions.
- User, role, tenant, provider, and service-identity changes.
- API key, certificate, and secret lifecycle operations.
- Workload submission, admission, placement, termination, and migration.
- Capacity changes, provider suspension, and device allocation changes.
- Checkpoint creation, restore, export, and deletion.
- Bid, auction, pricing, settlement, refund, and billing adjustments.
- Security-policy changes, administrative overrides, and incident-response actions.
- Deployment, image-signature, and infrastructure-policy decisions.

## 3. Required fields

Use structured events containing, where applicable:

- Event ID and schema version.
- UTC timestamp and ingestion timestamp.
- Actor identity and actor type.
- Tenant, provider, workload, node, and placement-generation identifiers.
- Action, target resource, and outcome.
- Authorization policy or reason code.
- Request/correlation ID and source service.
- Source address or client metadata where permitted.
- Change summary without sensitive payloads.

Record only information needed for accountability and investigation.

## 4. Integrity and access

Send security audit events to a centrally managed, access-controlled destination. Separate permission to produce events from permission to modify or delete retained records. Use append-only or tamper-evident storage controls where available.

Synchronize system clocks and preserve event ordering metadata. Do not assume timestamps alone establish a causal sequence across distributed services.

## 5. Privacy and retention

Never include raw passwords, tokens, private keys, or full sensitive request bodies. Redact or tokenize identifiers where appropriate for analytics. Set retention according to incident response, contractual, legal, and privacy requirements.

## 6. Reliability

Security-critical actions should not silently succeed when required audit recording fails. Define which operations must fail closed, which may use a durable local buffer, and how buffered events are retried. Monitor dropped events, delivery lag, schema errors, and storage exhaustion.

## 7. Review and alerting

Use audit events to detect unusual privilege changes, repeated denied actions, cross-tenant access attempts, policy overrides, and unexpected provider or agent behavior. Restrict access to audit searches and record sensitive audit-data access itself.

## 8. Validation criteria

- Privileged actions produce attributable audit events.
- Events contain stable correlation identifiers.
- Sensitive values are excluded or redacted.
- Audit records cannot be altered by ordinary service identities.
- Delivery failures and event loss are observable.
- Retention and deletion follow approved policy.