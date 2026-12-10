# Node Failure

## 1. Purpose

Define the response to GPU worker-node failure, including host crashes, operating-system faults, network loss, and suspected host compromise.

## 2. Detection

Use independent health signals where available: node heartbeats, Kubernetes node conditions, GPU health, provider-agent status, network reachability, and workload progress.

Classify the node as healthy, degraded, unreachable, quarantined, or recovering. State transitions must be timestamped and auditable.

## 3. Immediate actions

- Stop scheduling new work to the node.
- Mark its reported capacity stale or unavailable.
- Identify affected workloads and allocations.
- Determine whether workloads are still executing.
- Preserve relevant logs and metrics.
- Quarantine the node if compromise or unsafe isolation is suspected.

## 4. Workload recovery

For each workload, determine whether to wait for reconnection, restart, restore a checkpoint, migrate, or fail. Avoid duplicate execution when the original process may still be running.

Apply retry limits, workload deadlines, and placement-generation checks.

## 5. Node restoration

Before restoring capacity:

1. Verify operating-system and runtime health.
2. Validate GPU and driver inventory.
3. Confirm that prior tenant processes and temporary data have been cleaned up.
4. Verify the provider agent's identity and software integrity.
5. Reconcile active allocations.
6. Run required health checks.
7. Mark the node schedulable only after all required gates pass.

## 6. Capacity accounting

Do not release all allocations simply because the node is unreachable. Use an explicit state transition and reconciliation procedure to avoid conflicting allocations or inaccurate usage records.

## 7. Validation criteria

Test abrupt power loss, network partition, kernel failure, and node recovery. Confirm that scheduling excludes unhealthy nodes, workloads recover according to policy, and restored capacity is reconciled before reuse.