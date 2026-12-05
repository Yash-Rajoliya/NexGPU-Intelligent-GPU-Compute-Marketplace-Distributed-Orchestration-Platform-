# DGCM Provider Agent

The provider agent runs on GPU provider infrastructure and reports node capacity, GPU inventory and health to the Dynamic GPU Cluster & AI Compute Marketplace control plane.

## Responsibilities

- Register the agent with the identity service.
- Discover host and NVIDIA GPU information.
- Publish capacity snapshots and GPU health.
- Send heartbeat and liveness signals.
- Poll the workload service for assigned tasks.
- Report workload lifecycle events.
- Transfer checkpoint artifacts through the checkpoint service.
- Expose Prometheus-compatible metrics.
- Enforce startup and workload policy checks.

## Technology

- Go
- HTTP/JSON control-plane clients
- Context-based cancellation and graceful shutdown
- Prometheus text exposition
- Docker

## Configuration

Required environment variables:

| Variable | Description |
|---|---|
| `DGCM_AGENT_ID` | Unique agent identifier |
| `DGCM_PROVIDER_ID` | Registered provider identifier |
| `DGCM_CLUSTER_ID` | Provider cluster identifier |
| `DGCM_AGENT_TOKEN` | Agent service credential |
| `DGCM_IDENTITY_URL` | Identity service base URL |
| `DGCM_CAPACITY_URL` | Capacity service base URL |
| `DGCM_WORKLOAD_URL` | Workload service base URL |

Important optional variables:

| Variable | Default | Description |
|---|---|---|
| `DGCM_REGION` | Empty | Provider region |
| `DGCM_NODE_NAME` | Hostname | Node name reported to control plane |
| `DGCM_CHECKPOINT_URL` | Empty | Checkpoint service base URL |
| `DGCM_REGISTRATION_TOKEN` | Empty | Registration-specific credential |
| `DGCM_HEARTBEAT_INTERVAL` | `15s` | Heartbeat interval |
| `DGCM_DISCOVERY_INTERVAL` | `1m` | Capacity discovery interval |
| `DGCM_HEALTH_INTERVAL` | `30s` | Health-check interval |
| `DGCM_HTTP_TIMEOUT` | `10s` | HTTP request timeout |
| `DGCM_MAX_CONCURRENT_TASKS` | `4` | Intended workload concurrency limit |
| `DGCM_MAX_CHECKPOINT_BYTES` | `21474836480` | Maximum checkpoint size |
| `DGCM_METRICS_ADDRESS` | `127.0.0.1:9090` | Metrics listener |
| `DGCM_REQUIRE_TLS` | `true` | Require HTTPS for core service URLs |
| `DGCM_ALLOW_PRIVILEGED_TASKS` | `false` | Permit privileged task policy |

Provide credentials through a secret manager or orchestrator secret mechanism, not source control.

## Build and run

From this directory:

```bash
go test ./...
go vet ./...
go build ./cmd/provider-agent
```

Build the container:

```bash
docker build -t dgcm/provider-agent:local .
```

Run the agent with provider-specific environment variables configured:

```bash
docker run --rm \
  -e DGCM_AGENT_ID=agent-001 \
  -e DGCM_PROVIDER_ID=provider-001 \
  -e DGCM_CLUSTER_ID=cluster-001 \
  -e DGCM_AGENT_TOKEN="$DGCM_AGENT_TOKEN" \
  -e DGCM_IDENTITY_URL=https://identity.example.internal \
  -e DGCM_CAPACITY_URL=https://capacity.example.internal \
  -e DGCM_WORKLOAD_URL=https://workload.example.internal \
  dgcm/provider-agent:local
```

The example endpoints are placeholders. Replace them with actual service addresses and credentials.

## GPU discovery

The included discovery implementation invokes `nvidia-smi` and parses NVIDIA GPU UUID, model, memory, utilization and temperature. The binary and NVIDIA driver tooling must be available in the provider environment.

The default Docker image does not install the NVIDIA driver or configure GPU device access. GPU-aware deployment requires an appropriate host driver and container runtime configuration. Other GPU vendors require additional discovery adapters.

## Workload execution and isolation

The included command runtime is a development adapter, not a production tenant sandbox. It does not provide reliable process supervision, GPU allocation, CPU/memory cgroups, container namespaces or tenant isolation.

**Do not use the local command runtime for untrusted tenant workloads.** A production implementation should use Kubernetes or a hardened container runtime with:

- Explicit CPU, memory and GPU limits.
- Non-root execution and least-privilege security contexts.
- Seccomp/AppArmor or equivalent restrictions.
- Approved image registries and image digest verification.
- Controlled mounts and device access.
- Network policies and tenant separation.
- Runtime-managed termination and restart recovery.

## Checkpoints

Checkpoint files are transferred through the checkpoint service with configured size limits and temporary-file writes for downloads. Production integrations should also verify server-side checksum metadata, bind artifacts to tenant and workload authorization, and use durable object storage with encryption and lifecycle policies.

## Security and attestation

The startup checks validate credentials, endpoint transport settings and basic local host identity. The current local attestor is **not** a hardware-backed trust mechanism. Production deployments requiring host trust should integrate TPM-backed evidence, secure boot measurements and a trusted remote verifier.

Keep the metrics endpoint on a private network or behind an authenticated monitoring boundary.

## Operational limitations

The current batch provides an initial integration skeleton. Before production use, reconcile the exact HTTP paths and JSON schemas with the control-plane services, implement durable task leasing and idempotent execution, wire heartbeat reporting to the capacity client, and add integration tests against the deployed API contracts.
