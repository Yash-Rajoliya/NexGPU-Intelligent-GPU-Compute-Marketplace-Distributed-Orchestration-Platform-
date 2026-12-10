# Event Replay and Recovery

## 1. Purpose

Define controlled replay of retained events and reconciliation after consumer
failure, service outage, or restoration from backup.

## 2. Replay Use Cases

- Recover a consumer after processing failure.
- Rebuild a derived projection.
- Reconcile missing domain transitions.
- Validate event schema migrations.
- Recover from a partial deployment or regional outage.

Replay is not a substitute for authoritative database backups.

## 3. Preconditions

Before replay:
- Identify the topic, partitions, offsets, and time range.
- Identify the consumer group and affected projection.
- Confirm event retention covers the requested range.
- Verify schema compatibility.
- Establish the duplicate-side-effect risk.
- Decide whether replay will use production or isolated resources.
- Obtain required operator approval.

## 4. Replay Modes

### Projection rebuild

Write to a new projection or isolated destination, validate it, and switch
readers after reconciliation.

### Targeted repair

Replay a bounded range through an idempotent handler with explicit filters
and audit logging.

### Operational recovery

Resume a consumer group from a known offset after restoring the required
database state and verifying processing checkpoints.

## 5. Side-Effect Protection

Never replay billing, payment, provider command, or workload-dispatch events
blindly. Verify idempotency records and remote state first.

For workload execution, use attempt generations so an old event cannot start
or complete an obsolete attempt.

## 6. Offset Management

Record the selected offset range and reason for replay. Avoid changing offsets
for an active consumer group without coordinating its members and expected
processing state.

## 7. Reconciliation

Compare:
- Source aggregate versions.
- Projection versions.
- Reservation state and runtime observations.
- Checkpoint metadata and object artifacts.
- Usage records and source execution evidence.
- Ledger entries and source transaction identities.

Repair differences through documented workflows.

## 8. Dead-Letter Replay

Inspect and classify the cause before redriving a message. Correct incompatible
code or data first. Limit redrive rates and track the message's original
event ID and replay attempt.

## 9. Audit and Safety

Record operator, reason, offsets, target, counts, and result. Restrict payload
access and redact sensitive fields where feasible.

## 10. Validation

Test replay from the beginning of retention, partial replay, duplicate
delivery, schema upgrades, and replay interruption.