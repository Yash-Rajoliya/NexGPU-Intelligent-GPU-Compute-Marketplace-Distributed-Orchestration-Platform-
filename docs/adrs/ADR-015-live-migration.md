
# ADR-015: Capability-Gated Live Migration

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Runtime and Scheduler Architecture

## Context

Moving a running workload may improve placement, respond to provider failure, or release scarce capacity. However, live migration requires compatible source and destination environments and runtime support.

## Decision

Treat live migration as a capability-gated optimization rather than a universal workload guarantee. Where live migration is unsupported, use a documented checkpoint-and-restore or restart path if the workload is recoverable.

The scheduler and migration coordinator must track source, destination, and workload-attempt state durably.

## Rationale

Capability gating avoids promising transparent migration for workloads whose framework, hardware, driver, runtime, or device state cannot be transferred safely.

## Alternatives Considered

- **Require live migration for all workloads:** impractical for heterogeneous accelerators and runtimes.
- **Always terminate and restart:** simpler but may cause avoidable downtime and lost progress.
- **Use checkpoint-and-restore exclusively:** more portable for some workloads but still subject to checkpoint compatibility and transfer cost.

## Consequences

Positive:
- Clear distinction between supported migration modes.
- Explicit fallback behavior.
- Better observability of interruption and recovery.

Trade-offs:
- Multiple recovery paths require testing.
- Destination selection must consider compatibility.
- Migration adds resource and coordination overhead.
- Cross-provider migration may require large data transfers.

## Operational Requirements

- Validate source and destination compatibility.
- Reserve destination capacity before committing the move.
- Use checksummed checkpoint artifacts where applicable.
- Fence the old attempt before activating a replacement.
- Prevent duplicate side effects and duplicate billing.
- Define cancellation and rollback behavior.
- Record interruption, restore, and migration duration.

## Revisit When

Revisit as runtime capabilities, accelerator support, and measured migration behavior evolve.
