
# ADR-019: Continuous GPU Health Monitoring and Eligibility

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Provider Platform and Reliability Engineering

## Context

A discovered GPU is not necessarily healthy or eligible for workload placement. Hardware faults, driver issues, thermal conditions, provider connectivity, and stale telemetry can make nominal capacity unsafe to allocate.

## Decision

Maintain a health state for each GPU and its containing node/cluster using authenticated provider telemetry and supported validation signals. Scheduling and marketplace publication must use an explicit eligibility policy based on health, freshness, provider trust, and workload requirements.

## Rationale

Separating physical inventory from eligible capacity prevents the scheduler from treating every discovered device as available.

## Alternatives Considered

- **Static inventory only:** simpler but cannot represent changing health.
- **Periodic manual checks:** insufficient for dynamic provider fleets.
- **Trust self-reported health without validation:** risks stale or manipulated capacity state.

## Consequences

Positive:
- Better visibility into device availability.
- Reduced risk of scheduling onto known unhealthy hardware.
- Supports quarantine and recovery workflows.

Trade-offs:
- Telemetry ingestion and state reconciliation add complexity.
- False positives can reduce usable capacity.
- False negatives can cause workload failures.
- Provider reports do not necessarily constitute independent hardware attestation.

## Operational Requirements

- Track telemetry timestamp and freshness.
- Validate provider and device ownership.
- Define health states and allowed transitions.
- Quarantine devices when policy requires investigation.
- Prevent stale events from reviving newer failed states.
- Audit manual overrides.
- Measure detection delay, false-positive rates, and recovery time.

## Revisit When

Revisit as hardware assurance capabilities, provider scale, or operational evidence changes.
