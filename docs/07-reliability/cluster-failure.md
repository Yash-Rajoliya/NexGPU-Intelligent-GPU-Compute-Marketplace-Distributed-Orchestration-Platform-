# Cluster Failure

## 1. Purpose

Define how DGCM responds to the loss or degradation of a GPU cluster, including its control components, worker nodes, networking, and shared infrastructure.

## 2. Failure scenarios

- Kubernetes control plane unavailable.
- Cluster network or DNS failure.
- Widespread worker-node loss.
- GPU device-plugin failure.
- Shared storage or runtime failure.
- Cluster credentials or certificates expired.
- Configuration rollout causing broad workload failures.

## 3. Detection and impact assessment

Determine whether the issue affects scheduling only, workload execution, telemetry, storage, or all cluster functions. Identify affected nodes, workloads, tenants, and provider capacity.

Do not infer that all workloads have stopped because the cluster API is unavailable.

## 4. Containment

- Disable new placements into the affected cluster.
- Preserve authoritative workload and reservation state outside the failed cluster where the architecture supports it.
- Prevent automated rollout or scaling actions from worsening the incident.
- Apply provider or cluster quarantine when integrity is uncertain.
- Route new eligible work to another healthy cluster if policy and capacity permit.

## 5. Recovery options

Select the least risky recovery path:

- Repair the existing control plane.
- Replace failed nodes.
- Rebuild the cluster from approved infrastructure definitions.
- Restore required cluster configuration and credentials.
- Recreate workloads from durable specifications.
- Restore checkpoints to eligible replacement capacity.

Avoid rebuilding over state that may still be authoritative or preserving compromised components merely to reduce recovery time.

## 6. Reconciliation

After cluster recovery, compare desired workloads and reservations with actual running workloads, GPU assignments, and storage attachments. Use idempotent reconciliation and explicit generation identifiers.

## 7. Validation criteria

Exercise control-plane outage, broad node failure, and cluster rebuild scenarios. Verify workload accounting, capacity correctness, tenant isolation, and recovery of the cluster's approved configuration.