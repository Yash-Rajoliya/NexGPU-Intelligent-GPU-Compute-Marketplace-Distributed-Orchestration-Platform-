# Regional Failure

## 1. Purpose

Define how DGCM detects, contains, and recovers from partial or complete loss of a deployment region.

## 2. Regional dependencies

Map regional services and their dependencies, including compute clusters, databases, Kafka, cache, object storage, secrets management, networking, DNS, identity, and observability.

Classify each dependency as region-local, replicated, globally managed, or externally dependent. A regional failover plan is incomplete if a supposedly global dependency has a hidden regional dependency.

## 3. Failure detection

Use independent health signals and defined thresholds to distinguish a regional outage from a network partition or isolated service failure. Avoid allowing two regions to independently assume exclusive ownership of the same state.

## 4. Failover prerequisites

Before routing traffic to a recovery region, verify:

- Required capacity and compatible GPU resources exist.
- The recovery region has the necessary application and infrastructure versions.
- Identity, secrets, certificates, and authorization policies are available.
- Data replication and recovery points meet approved objectives.
- The authoritative write region or failover epoch is established.
- Data-residency and provider eligibility policies remain satisfied.

## 5. Workload continuity

Running workloads may not survive a regional failure. Determine whether each workload can restart, restore from a replicated checkpoint, or must be marked interrupted.

Do not schedule sensitive workloads in another region if doing so violates tenant policy or data-residency requirements.

## 6. State reconciliation

Use explicit ownership, epochs, fencing, or equivalent mechanisms to prevent split-brain writes. Reconcile workload status, reservations, market transactions, checkpoint metadata, and billing after failover.

## 7. Failback

Return to the primary region only after it is healthy, state has been reconciled, and ownership has been transferred safely. Avoid automatic failback while recovery-region state is still changing.

## 8. Validation criteria

Run regional failover exercises that include data replication lag, unavailable identity dependencies, and partial network partitions. Measure actual recovery time and data loss against the approved RTO and RPO.