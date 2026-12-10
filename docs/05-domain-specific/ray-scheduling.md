# Ray Scheduling

## 1. Purpose

Define the integration between the GPU marketplace scheduler and Ray for distributed AI/ML workloads.

Ray provides workload-level distributed execution primitives. The marketplace scheduler remains responsible for commercial eligibility, provider trust, capacity commitments, and allocation coordination.

## 2. Responsibilities

| Component | Responsibility |
|---|---|
| Marketplace | Offers, pricing, bids, and accepted terms |
| Capacity service | GPU inventory, health, and allocatable capacity |
| Scheduler service | Placement, reservations, quotas, and recovery decisions |
| Ray integration | Translate approved allocations into Ray-compatible resources and runtime configuration |
| Ray cluster | Schedule tasks and actors within its admitted resource envelope |
| Provider agent | Report infrastructure state and integrate with the provider runtime |
| Billing service | Record billable resource usage |

Ray's internal scheduling view must not become an independent authority for marketplace capacity.

## 3. Resource mapping

Map approved GPU allocations into Ray node and resource declarations. Include GPU count, custom accelerator labels where supported, CPU and memory resources, and any required placement constraints.

Custom resource labels are scheduling signals, not security boundaries. Enforce isolation at the container, runtime, operating-system, and infrastructure layers.

## 4. Submission workflow

1. Validate the workload specification and tenant permissions.
2. Determine resource and topology requirements.
3. Reserve compatible provider capacity.
4. Provision or select the Ray cluster.
5. Configure the runtime with the approved resource envelope.
6. Submit the workload and record the Ray job identifier.
7. Monitor job and node state.
8. Reconcile observed resource usage with scheduler allocations.
9. Release capacity after confirmed completion or termination.

## 5. Placement groups

For distributed workloads that require coordinated resource placement, use Ray placement groups or equivalent runtime constructs when appropriate. Validate whether the requested bundles can fit the actual cluster topology.

A placement group does not replace platform-level reservations across providers or regions.

## 6. Failure handling

Handle Ray head-node failure, worker loss, actor failure, job submission timeout, duplicate submission, and cluster disconnection. Persist a platform operation ID so a retry can reconcile an existing Ray job instead of unintentionally creating another.

When runtime state and platform state disagree, reconcile using authenticated runtime observations and durable allocation records.

## 7. Checkpointing and recovery

Use framework-supported checkpointing or application recovery mechanisms. The integration should record checkpoint references and resume compatibility, but must not assume that every Ray task or actor is automatically recoverable.

## 8. Security

Use tenant-scoped identities, approved images, restricted network access, and secrets management. Prevent one tenant from accessing another tenant's Ray dashboard, object store, logs, or runtime credentials.

## 9. Observability

Capture platform workload ID, Ray job ID, cluster ID, resource mapping, scheduling delay, task failures, and allocation generation. Avoid exposing sensitive arguments or environment variables in logs.

## 10. Compatibility and testing

Pin supported Ray versions and validate resource declaration semantics against each version. Test single-node and multi-node GPU jobs, placement groups, worker loss, duplicate submissions, cancellation, and cleanup.

## 11. Limitations

Ray resource declarations describe scheduler-visible resources; they do not independently prove physical GPU health, hardware isolation, or marketplace allocation exclusivity.