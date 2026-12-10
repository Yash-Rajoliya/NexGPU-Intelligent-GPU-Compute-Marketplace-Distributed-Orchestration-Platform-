# Chaos Engineering

## 1. Purpose

Define a controlled method for testing DGCM's resilience by introducing planned failures and verifying observable system behavior.

## 2. Principles

- Start with a clear hypothesis.
- Establish a measurable steady-state baseline.
- Limit experiments to an approved blast radius.
- Define abort conditions and recovery steps before execution.
- Preserve tenant isolation and financial correctness.
- Use production experiments only with explicit authorization and safeguards.
- Record findings and track corrective actions.

Chaos engineering is not uncontrolled disruption. Every experiment must have a known owner, scope, risk assessment, and rollback plan.

## 3. Experiment lifecycle

1. Select a reliability hypothesis.
2. Identify affected components, tenants, and failure domains.
3. Define baseline metrics and expected behavior.
4. Assess safety and obtain required approvals.
5. Execute the experiment in a suitable environment.
6. Observe the system and verify the hypothesis.
7. Stop or roll back when an abort condition is met.
8. Restore the environment and reconcile state.
9. Document evidence and remediation.

## 4. Recommended experiments

| Experiment | Hypothesis |
|---|---|
| Kill a stateless API instance | Remaining instances continue serving eligible requests |
| Interrupt Redis | Cache-dependent features degrade without corrupting authoritative state |
| Stop a Kafka consumer | Backlog grows visibly and processing resumes safely |
| Interrupt database connectivity | State-changing requests fail safely or reconcile ambiguous outcomes |
| Terminate a scheduler during placement | Recovery does not duplicate exclusive GPU allocation |
| Disconnect a provider agent | Uncertain capacity is not assigned to new workloads |
| Simulate GPU loss | Affected workloads follow their recovery policies |
| Interrupt checkpoint upload | Partial artifacts are not marked restorable |
| Block a regional dependency | Failover respects ownership and recovery policy |

## 5. Safety controls

- Use synthetic or approved test workloads.
- Exclude critical production tenants unless the experiment is explicitly authorized.
- Limit the number of affected nodes, services, and requests.
- Set maximum duration and automatic abort thresholds.
- Verify backup, rollback, and incident contacts before high-impact tests.
- Avoid destructive database or key operations without an isolated recovery plan.
- Never run uncontrolled node or network chaos against shared production infrastructure.

## 6. Success criteria

A successful experiment validates the expected behavior, not merely the completion of the fault injection. Check service health, user-visible errors, workload state, resource reservations, event delivery, data integrity, and recovery time.

## 7. Governance

Maintain an experiment register containing the hypothesis, environment, approvals, scope, fault injected, observed outcome, evidence, and corrective actions.

## 8. Validation criteria

Repeat experiments after major architectural changes and significant remediation. Track recurrence of known failure modes and require evidence that previously identified weaknesses have been addressed.