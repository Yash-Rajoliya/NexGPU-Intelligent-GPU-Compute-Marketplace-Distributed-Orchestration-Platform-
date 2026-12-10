# GPU Health Monitoring

## 1. Purpose

Describe how provider agents and platform services monitor GPU and node health to protect workload execution and marketplace correctness.

## 2. Monitoring signals

### GPU signals
- Device availability and enumeration
- Memory usage and error indicators
- Utilization and power/thermal metrics where supported
- Driver and runtime errors
- Hardware error counters exposed by the vendor
- Device reset or disappearance events

### Node signals
- CPU and RAM pressure
- Disk capacity and I/O health
- Network connectivity and packet/error metrics
- Container runtime and orchestration-agent status
- Kernel, driver, and host-level faults
- Agent heartbeat and inventory consistency

### Workload signals
- Execution status and exit codes
- GPU allocation compliance
- Application health checks
- Checkpoint progress and recovery status
- Resource saturation and deadline risk

Metric availability varies by GPU vendor, device generation, driver, and deployment environment.

## 3. Health model

Use normalized states:

- `HEALTHY`: Required checks pass and telemetry is fresh.
- `DEGRADED`: Operation continues but one or more non-critical signals are impaired.
- `SUSPECT`: Evidence is inconsistent or indicates a possible failure.
- `UNHEALTHY`: A required health check has failed.
- `UNKNOWN`: Evidence is absent or too stale to establish health.
- `MAINTENANCE`: The resource is intentionally withheld.
- `QUARANTINED`: The resource is isolated pending investigation.

`UNKNOWN` must not be treated as `HEALTHY`.

## 4. Observation pipeline

1. The provider agent collects metrics and device inventory.
2. The agent timestamps and authenticates observations.
3. The capacity service validates identity, freshness, and schema.
4. Health evaluators apply thresholds and policy.
5. State transitions emit versioned health events.
6. Marketplace listings and scheduler eligibility are updated.
7. Alerts and incident records are created for actionable conditions.

Separate raw observations from derived health state so thresholds can evolve without losing diagnostic evidence.

## 5. Freshness and heartbeat

Define heartbeat intervals and stale thresholds by deployment profile. A stale agent should trigger `UNKNOWN` or a stricter eligibility state, not a fabricated healthy reading.

Out-of-order observations must not overwrite newer state. Use observation timestamps together with monotonic sequence numbers or inventory generations where possible.

## 6. Health actions

| Condition | Example response |
|---|---|
| Brief metric gap | Alert or mark confidence reduced |
| Repeated heartbeat loss | Mark state unknown and block new placement |
| GPU disappears | Quarantine device and reconcile running allocations |
| Thermal or hardware fault | Apply vendor-aware policy; restrict or quarantine as needed |
| Driver mismatch | Mark incompatible for affected workload requirements |
| Inventory conflict | Freeze affected resource updates pending reconciliation |
| Confirmed compromise | Quarantine and initiate security response |

Thresholds must be hardware-aware and validated in the target environment.

## 7. Scheduling integration

The scheduler must recheck health at placement time and must not rely solely on a marketplace search result. A health change after placement should trigger a defined action for the running workload, such as alerting, migration, checkpointing, or termination according to policy.

## 8. Metrics and alerts

Track agent heartbeat age, missing telemetry, GPU error rates, state-transition counts, time to quarantine, false-positive rate, recovery duration, and the difference between advertised and eligible capacity.

## 9. Data retention

High-frequency metrics may use a shorter retention period than incident summaries and state transitions. Retention and access policies should reflect operational needs, cost, privacy, and compliance requirements.