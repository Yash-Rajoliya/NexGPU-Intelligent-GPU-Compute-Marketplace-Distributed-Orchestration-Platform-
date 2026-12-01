CREATE INDEX IF NOT EXISTS idx_workloads_active
    ON workloads(tenant_id, created_at DESC)
    WHERE status IN (
        'QUEUED',
        'SCHEDULING',
        'RESERVED',
        'STARTING',
        'RUNNING',
        'CHECKPOINTING',
        'PREEMPTED'
    );

CREATE INDEX IF NOT EXISTS idx_gpus_schedulable
    ON gpus(cluster_id, model, memory_mib)
    WHERE status = 'AVAILABLE'
      AND health_status IN ('HEALTHY', 'DEGRADED');

CREATE INDEX IF NOT EXISTS idx_clusters_schedulable
    ON clusters(region, status, available_gpu_count)
    WHERE status IN ('ACTIVE', 'DEGRADED')
      AND available_gpu_count > 0;

CREATE INDEX IF NOT EXISTS idx_capacity_reservations_active
    ON capacity_reservations(cluster_id, expires_at)
    WHERE status = 'ACTIVE';

CREATE INDEX IF NOT EXISTS idx_placements_active
    ON workload_placements(cluster_id, status, created_at)
    WHERE status IN ('RESERVED', 'COMMITTED', 'RUNNING');

CREATE INDEX IF NOT EXISTS idx_bids_active
    ON marketplace_bids(auction_id, maximum_price_per_gpu_hour DESC)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_auctions_active
    ON auctions(ends_at)
    WHERE status IN ('SCHEDULED', 'RUNNING');

CREATE INDEX IF NOT EXISTS idx_checkpoints_ready
    ON checkpoints(workload_id, sequence_number DESC)
    WHERE state = 'READY';

CREATE INDEX IF NOT EXISTS idx_outbox_pending
    ON outbox_events(available_at, created_at)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_audit_logs_action
    ON audit_logs(action, occurred_at DESC);