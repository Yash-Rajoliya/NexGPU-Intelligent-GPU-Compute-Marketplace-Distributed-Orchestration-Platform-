# Multi-Region Routing

## 1. Objective

Define routing considerations for operating DGCM across multiple cloud regions. Regional deployment is an architectural option; it must not be considered active until the application state model, infrastructure, and operational procedures support it.

## 2. Regional responsibilities

Each region may host:

- API ingress and regional gateway capacity.
- Workload, marketplace, and capacity services.
- Scheduler components and regional GPU capacity.
- Regional caches and messaging infrastructure.
- Checkpoint and artifact access paths.
- Monitoring and operational components.

Some resources may be global or shared, but shared services must have explicit availability, latency, security, and data-residency requirements.

## 3. Routing strategies

| Strategy | Use case | Trade-off |
|---|---|---|
| Latency-based routing | Send clients toward a nearby healthy region | Does not guarantee data locality |
| Weighted routing | Gradually shift traffic or distribute load | Requires careful capacity management |
| Failover routing | Send traffic to a standby region | Depends on health checks and recovery readiness |
| Geolocation routing | Apply location-based routing requirements | Needs legal and operational review |
| Explicit regional endpoints | Let clients choose a region | Simpler semantics but more client complexity |

Choose the routing method according to the availability target, tenant placement model, and data consistency constraints.

## 4. Workload placement

The scheduler should consider GPU type, accelerator memory, regional availability, price, provider reliability, data locality, latency, and tenant policy.

Do not assume that a workload can be transparently migrated across regions. Checkpoint compatibility, GPU architecture, container image availability, data transfer cost, and training framework support may prevent or delay migration.

## 5. Stateful services

Define the source of truth for workload state, marketplace listings, capacity reservations, billing records, and checkpoints.

For each data domain, specify:

- Single-writer or multi-writer behavior.
- Replication method and consistency model.
- Conflict resolution and idempotency.
- Recovery point objective (RPO).
- Recovery time objective (RTO).
- Regional failover and failback procedure.

Billing ledgers and scheduler reservations require particular care: DNS failover alone does not prevent duplicate billing or double allocation.

## 6. Failure detection and failover

A regional failover plan should define health signals, thresholds, operator approvals where required, traffic-shift behavior, and rollback conditions. Avoid flapping between regions due to transient errors.

A healthy load balancer does not prove that regional data services, scheduling, or provider capacity are usable. Include application-level and dependency-aware health checks.

## 7. Security and compliance

- Use explicit trust relationships across accounts and regions.
- Encrypt data in transit and at rest.
- Restrict cross-region replication and access permissions.
- Confirm data-residency and retention requirements.
- Keep regional secrets and deployment permissions appropriately scoped.
- Audit cross-region data movement and administrative actions.

## 8. Cost considerations

Evaluate inter-region data transfer, checkpoint movement, replication, duplicated capacity, private connectivity, and observability costs. For GPU workloads, compare the cost of moving data against the cost and time of rescheduling compute nearer to the data.

## 9. Testing

Run planned exercises covering:

1. Loss of regional ingress.
2. Regional application failure.
3. Data-service unavailability.
4. Scheduler leadership or lease recovery.
5. Provider disconnection.
6. Checkpoint restore and workload resumption.
7. Billing reconciliation after failover.
8. Failback to the preferred region.

Record recovery times, data loss, duplicate operations, and manual interventions.

## 10. Readiness checklist

- [ ] Regional architecture and data ownership are documented.
- [ ] DNS or traffic-manager health checks are configured.
- [ ] RPO and RTO targets are approved.
- [ ] Scheduler reservations remain safe during failover.
- [ ] Checkpoint portability is tested across supported GPU environments.
- [ ] Billing reconciliation is idempotent.
- [ ] Regional access and replication are audited.
- [ ] Failover and failback exercises are completed.
