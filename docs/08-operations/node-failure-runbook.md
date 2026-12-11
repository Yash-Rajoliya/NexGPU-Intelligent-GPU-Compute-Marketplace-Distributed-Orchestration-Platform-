
# Node Failure Runbook

## 1. Purpose

Restore safe service after a provider node becomes unhealthy, unreachable, or unavailable.

## 2. Detection

Use node heartbeats, agent status, Kubernetes/node runtime health, GPU telemetry, workload failures, and network signals. Confirm whether the problem is isolated to one node or indicates a cluster, provider, network, or regional incident.

## 3. Containment

1. Identify the node, provider, cluster, region, and affected GPUs.
2. Mark the node suspect or unavailable according to health policy.
3. Stop scheduling new workloads onto the node.
4. Determine whether existing workloads are still running or unreachable.
5. Prevent duplicate execution before retrying or migrating workloads.
6. Preserve telemetry and relevant logs.

## 4. Workload Recovery

List active and recently interrupted workloads. For each workload, follow its retry, checkpoint, migration, and termination policy. Verify checkpoint integrity and replacement capacity before restoration. Ensure billing records distinguish actual usage from recovery attempts and avoid duplicate charges.

## 5. Diagnosis

Check host reachability, agent heartbeat, node conditions, disk and memory pressure, GPU status, network connectivity, runtime health, and recent configuration/deployment changes. Coordinate with the provider for host-level inspection.

## 6. Recovery

- Repair or replace the node, or formally decommission it.
- Re-establish trusted agent connectivity.
- Reconcile the node's observed hardware with its registered inventory.
- Run health and security checks.
- Validate telemetry, scheduling eligibility, and workload isolation.
- Return capacity gradually where supported.

## 7. Escalation

Escalate if multiple nodes fail, workloads remain unaccounted for, checkpoint state is inconsistent, the provider is unreachable, or suspicious behavior is detected.

## 8. Closure Checklist

- [ ] Node state and capacity eligibility are accurate.
- [ ] Workloads have a recorded outcome.
- [ ] No duplicate workload attempts remain active.
- [ ] Billing and checkpoint state are reconciled.
- [ ] Root cause or next diagnostic action is recorded.
- [ ] Provider and tenant communications are complete.
