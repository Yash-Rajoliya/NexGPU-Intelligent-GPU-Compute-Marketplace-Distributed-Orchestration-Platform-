# Event Schema Evolution

## 1. Purpose

Define how event schemas evolve without unexpectedly breaking producers,
consumers, or retained event replay.

## 2. Versioning

Every event should have a stable event type and an explicit schema version
or a compatible schema-registry identity.

Schema versioning must be consistent with the selected serialization format
and registry policy.

## 3. Compatibility

### Backward compatibility

New consumers can read events written with an older supported schema.

### Forward compatibility

Older consumers can safely process events written with a newer compatible
schema.

### Full compatibility

Both directions are supported under the defined compatibility rules.

Choose the required policy per topic based on producer and consumer
deployment order.

## 4. Safe Changes

Generally safer changes include:
- Adding an optional field with a well-defined default.
- Adding a new event type.
- Adding an enum value only when consumers tolerate unknown values.
- Extending metadata without changing existing field semantics.

Potentially breaking changes include:
- Removing or renaming a field.
- Changing a field's type or units.
- Changing nullability or default meaning.
- Reinterpreting an existing enum.
- Reusing an event type for a different business meaning.

## 5. Expand-and-Contract

1. Define the new schema.
2. Update consumers to tolerate both old and new representations.
3. Deploy compatible consumers.
4. Deploy producers that emit the new representation.
5. Observe compatibility and processing metrics.
6. Retire old fields only after the replay and retention windows permit it.

## 6. Semantic Compatibility

A structurally valid schema may still be semantically incompatible. Changes
to currency, time units, resource identifiers, status transitions, or pricing
meaning require explicit contract review.

## 7. Historical Replay

Consumers must handle every schema version that may still exist in retained
topics or dead-letter queues. Alternatively, use a controlled transformation
step with validation and auditability.

## 8. Validation

Use schema compatibility checks in CI, consumer contract tests, example
payloads, and replay tests across supported versions.

## 9. Governance

Record the event owner, consumers, compatibility policy, deprecation date,
and migration plan for each significant event contract.