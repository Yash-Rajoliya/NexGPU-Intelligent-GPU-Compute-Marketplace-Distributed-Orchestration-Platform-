# Dead-Letter Strategy

## 1. Purpose

Provide a controlled path for events that cannot be processed after the
approved retry policy.

## 2. Eligibility

Messages may be dead-lettered when:
- The payload is permanently invalid.
- A required schema version is unsupported.
- A business invariant fails and retry cannot resolve it.
- A dependency failure exceeds the retry budget.
- Processing repeatedly fails due to a classified, persistent error.

Do not route every transient failure immediately to the dead-letter topic.

## 3. Dead-Letter Envelope

Include:
- Original event ID and type.
- Original topic, partition, and offset.
- Original schema version.
- Consumer group or handler identity.
- First failure and latest failure timestamps.
- Attempt count.
- Sanitized error category and diagnostic reference.
- Correlation ID.
- Replay status.

Avoid copying secrets or unrestricted payload content into diagnostic fields.

## 4. Processing Flow

1. Classify the failure.
2. Apply bounded retries for transient errors.
3. Persist or publish the dead-letter record reliably.
4. Advance the original message only after the chosen dead-letter guarantee
   has been satisfied.
5. Alert according to severity and volume.
6. Investigate and correct the underlying cause.
7. Replay through a controlled, idempotent workflow.

## 5. Critical Events

For billing, reservation, and workload execution events, dead-lettering must
not silently discard the required business action. Create a visible unresolved
state and a reconciliation path.

## 6. Replay Controls

Require authorization, bounded batch size, rate limits, and audit records.
Preserve the original event identity so replay does not create a new logical
business operation.

## 7. Security and Retention

Restrict topic and console access. Apply retention and deletion rules to
dead-letter payloads, which may contain tenant-linked operational data.

## 8. Observability

Track dead-letter count, age, failure category, replay attempts, resolution
time, and recurring poison-message patterns.

## 9. Testing

Test malformed payloads, repeated transient failures, unavailable DLQ
destination, duplicate redrive, and a corrected consumer processing an
old message.