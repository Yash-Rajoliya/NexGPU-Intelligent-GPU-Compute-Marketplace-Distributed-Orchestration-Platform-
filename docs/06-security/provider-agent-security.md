# Provider Agent Security

## 1. Purpose

Protect the provider agent that reports GPU-node status, registers capacity, and participates in workload lifecycle operations. The agent operates in a provider-controlled environment and must be treated as a high-value security boundary.

## 2. Trust assumptions

A registered agent is not automatically trustworthy forever. A provider host may be misconfigured, compromised, or intentionally malicious. Agent reports are evidence to be validated, not absolute proof of physical hardware state or workload isolation.

## 3. Identity and enrollment

- Assign each agent a unique identity tied to a provider and node.
- Use an authenticated enrollment process with expiring enrollment credentials.
- Issue short-lived credentials or support certificate rotation.
- Bind credentials to the authorized provider and node scope.
- Support revocation and quarantine for lost, compromised, or decommissioned agents.
- Prevent one agent from impersonating another node.

## 4. Communication security

- Authenticate agent-to-control-plane connections.
- Use TLS, preferably mutual TLS where supported.
- Validate server identity and certificate chains.
- Restrict outbound destinations to approved control-plane endpoints.
- Avoid exposing administrative listeners publicly.
- Apply request size limits, rate limits, replay protection, and input validation.

## 5. Least privilege

The agent should have only the permissions required to report health, inventory, telemetry, and authorized workload operations. It must not possess broad platform administrator credentials or unrestricted access to tenant data.

Separate read-only reporting from sensitive lifecycle operations. Require server-side authorization for actions that change workload or node state.

## 6. Telemetry validation

Validate reported GPU identifiers, memory, utilization, temperature, driver versions, health status, and capacity against expected schemas and platform-side observations where possible. Detect impossible values, abrupt unexplained changes, duplicate identifiers, stale timestamps, and inconsistent inventory.

Provider-reported metrics alone cannot prove that the reported GPU exists, is dedicated, or is free from hidden workloads.

## 7. Update security

- Distribute agent updates from approved signed artifacts.
- Verify signatures before installation.
- Use controlled rollout and health checks.
- Support rollback to a known-good version.
- Prevent remote commands from becoming an unrestricted shell.
- Audit privileged operations and configuration changes.

## 8. Local host protection

Run the agent under a dedicated OS identity with minimal privileges. Protect its configuration, credentials, logs, and update mechanism. Restrict local IPC and administrative ports. Avoid storing tenant secrets in agent-readable paths.

## 9. Compromise response

Revoke agent credentials, mark its capacity unavailable, stop new placements, and reconcile workloads assigned to the node. Preserve relevant telemetry and logs. Restore trust only after the host or agent has been investigated and re-enrolled through an approved process.

## 10. Validation criteria

- Agent identities are unique, scoped, and revocable.
- Invalid or stale telemetry is rejected or flagged.
- Agent updates require trusted signatures.
- Publicly reachable management listeners are absent or explicitly protected.
- Revoked agents cannot continue authorized control-plane operations.
- The platform does not equate provider claims with hardware attestation.