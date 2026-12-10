
# Provider Agent Architecture

## 1. Purpose

Define the architecture and security responsibilities of the provider agent that communicates node and GPU state to the platform and performs approved node-side operations.

## 2. Responsibilities

The agent may:
- Register or identify its enrolled installation.
- Report node and GPU inventory.
- Collect health and utilization observations.
- Report runtime capabilities and version information.
- Receive authenticated, authorized operations within its assigned scope.
- Report execution and operational outcomes.
- Expose local diagnostics under controlled access.

The agent must not independently change marketplace prices, billing records, tenant ownership, or platform-wide authorization policy.

## 3. Logical Components

### Identity and enrollment

Establishes the agent's identity and associates it with an authorized provider and cluster. Enrollment credentials must be provisioned, rotated, and revoked through a documented process.

### Inventory collector

Collects CPU, memory, GPU, driver, runtime, and node information from supported host interfaces.

### Health collector

Reports device health, process status, agent connectivity, and relevant hardware or runtime errors.

### Report publisher

Sends versioned, authenticated reports with timestamps, correlation context, and freshness information.

### Command handler

Validates received operations, checks the authorized scope, applies bounded execution, and records outcomes.

### Runtime adapter

Connects approved platform operations to the supported local runtime. It must use a defined allowlist of operations rather than execute arbitrary commands supplied by a tenant.

## 4. Trust and Authorization

The provider agent is a privileged component. It should:
- Use a unique identity scoped to its enrollment.
- Authenticate control-plane communication.
- Validate command identity and target ownership.
- Reject unknown or expired operations.
- Apply replay protection where applicable.
- Keep credentials out of logs and workload environments.
- Limit host privileges and filesystem access.
- Record security-sensitive actions.
- Support credential revocation and agent decommissioning.

A compromised agent may falsify observations. Server-side policy and provider-risk controls must account for this limitation.

## 5. Communication

Reports should be versioned and bounded in size. Retries should use backoff and avoid uncontrolled request amplification.

Commands must define an operation ID, target resource, authorization context, deadline, idempotency behavior, and result schema.

The communication model must specify whether agents initiate outbound connections, receive commands through polling, or use a supported bidirectional channel. Network assumptions must be reflected in deployment and firewall configuration.

## 6. Offline and Stale Behavior

When connectivity is lost:
- The agent should preserve local diagnostic information within bounded storage.
- It should avoid replaying stale commands without validation.
- The control plane should mark reports stale according to policy.
- New allocations should not rely on indefinitely stale inventory.
- Reconnection should trigger reconciliation of local and platform state.

## 7. Upgrade and Compatibility

Agent releases must identify supported operating systems, GPU drivers, runtime versions, and protocol versions. Rollouts should include health checks and a rollback path.

Protocol changes must remain compatible with the platform's supported rollout strategy.

## 8. Resource Isolation

The agent must not expose host control sockets, privileged operations, or device-management credentials to tenant workloads. Runtime operations should be isolated from arbitrary user input.

## 9. Observability

Record agent version, last report time, communication failures, command outcomes, inventory collection errors, and supported capabilities.

## 10. Validation

Test enrollment, authentication failure, credential revocation, stale reports, malformed commands, replay attempts, agent restart, connectivity loss, privilege restrictions, and upgrade compatibility.
