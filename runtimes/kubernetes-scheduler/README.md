# DGCM Kubernetes Scheduler Runtime

A scheduling runtime for the Dynamic GPU Cluster & AI Compute Marketplace. It
polls the control plane for pending workloads and available GPU capacity, filters
infeasible nodes, scores feasible placements, and submits placement decisions.

## Responsibilities

- Priority-aware pending-workload queue.
- GPU, GPU-memory, CPU, RAM, region, health, label, and budget filtering.
- Cost/resource-fit scoring.
- Optional spot-capacity policy.
- Preemption coordination with checkpoint and workload services.
- Helpers for bin packing, gang placement, topology, fair-share, and reservations.
- Prometheus-compatible metrics endpoint.

## Build

Requires Go 1.23 or newer.

```bash
go build ./...
go test ./...
go vet ./...

Configuration
Variable	Default	Purpose
DGCM_CAPACITY_URL	http://capacity-service:8080	Capacity API
DGCM_SCHEDULER_URL	http://scheduler-service:8080	Claims and placements API
DGCM_WORKLOAD_URL	http://workload-service:8080	Pending workloads API
DGCM_CHECKPOINT_URL	http://checkpoint-service:8080	Checkpoint API
DGCM_SERVICE_TOKEN	empty	Bearer token for service-to-service authentication
DGCM_CLUSTER_NAME	default	Scheduler cluster identity
DGCM_NAMESPACE	dgcm-workloads	Workload namespace setting
DGCM_SCHEDULER_ID	kubernetes-scheduler	Scheduler identity
DGCM_POLL_INTERVAL	2s	Poll interval
DGCM_REQUEST_TIMEOUT	5s	HTTP request timeout
DGCM_LEASE_DURATION	30s	Workload claim lease
DGCM_MAX_CONCURRENT	64	Maximum workloads processed per cycle
DGCM_MAX_QUEUE_BATCH	100	Maximum pending-workload/candidate batch
DGCM_METRICS_ADDRESS	0.0.0.0:9090	Metrics and health listener
DGCM_REQUIRE_TLS	true	Require HTTPS and a service token
DGCM_ENABLE_PREEMPTION	true	Preemption feature flag
DGCM_ENABLE_GANG	true	Gang scheduling feature flag
DGCM_ENABLE_SPOT	true	Spot-capacity feature flag
DGCM_ENABLE_FAIR_SHARE	true	Fair-share feature flag
DGCM_ENABLE_TOPOLOGY	true	Topology feature flag

When DGCM_REQUIRE_TLS=true, all configured service URLs must use HTTPS.
Development environments can explicitly set it to false; do not use that
setting for untrusted production networks.
API contract assumptions
The client adapters assume these endpoints:
- GET /v1/capacity/candidates?cluster=all&limit=N
- GET /v1/workloads?status=PENDING&limit=N
- POST /v1/scheduler/claims
- DELETE /v1/scheduler/claims/{workloadId}
- POST /v1/scheduler/placements
- POST /v1/workloads/{workloadId}/reject
- POST /v1/checkpoints
- POST /v1/workloads/{workloadId}/suspend
The candidate and workload list responses use an items array. Claims return
{"claimed": true} and checkpoint creation returns {"id": "..."}. These
contracts must be aligned with the actual DGCM service controllers before
deployment.
Important limitations
This is a control-plane adapter and scheduling core, not a complete Kubernetes
Scheduling Framework plugin. The Bind, PreBind, and Permit types are
extension points; the current main loop records placements through the DGCM
scheduler service and does not directly create Kubernetes Binding objects.

The queue and reservation helper are in-memory. They do not provide durable
recovery, cross-replica coordination, or atomic GPU allocation. The gang helper
must use a real transactional reservation implementation to guarantee all-or-
nothing gang placement. The current polling loop does not automatically invoke
the preemption planner.

Before production use:
1. Integrate Kubernetes client-go and the Scheduling Framework if direct pod
   scheduling is required.
2. Implement atomic, idempotent claims and resource reservations server-side.
3. Add leader election or a distributed lease to prevent duplicate schedulers.
4. Ensure service identity and tenant identity are verified by trusted auth.
5. Validate the API paths and JSON schemas against deployed services.
6. Add integration tests for retries, stale capacity, concurrent claims,
   gang rollback, and interrupted scheduling cycles.
7. Restrict /metrics and /healthz to trusted network paths.
The scheduler never treats a placement score as a guarantee of resource
reservation; the control plane must validate and reserve capacity atomically.