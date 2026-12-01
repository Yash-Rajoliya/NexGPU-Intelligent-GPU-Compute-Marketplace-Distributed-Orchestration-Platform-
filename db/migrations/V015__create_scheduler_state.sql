CREATE TABLE IF NOT EXISTS scheduler_state (
    workload_id UUID PRIMARY KEY REFERENCES workloads(workload_id),
    scheduling_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    current_placement_id UUID REFERENCES workload_placements(placement_id),
    attempt_count INTEGER NOT NULL DEFAULT 0,
    last_failure_code VARCHAR(128),
    last_failure_message TEXT,
    next_retry_at TIMESTAMPTZ,
    scheduler_epoch BIGINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_scheduler_status
        CHECK (scheduling_status IN (
            'PENDING',
            'PLACED',
            'COMMITTED',
            'WAITING_FOR_CAPACITY',
            'PREEMPTED',
            'FAILED',
            'CANCELLED'
        )),

    CONSTRAINT chk_scheduler_attempts
        CHECK (attempt_count >= 0)
);

CREATE INDEX IF NOT EXISTS idx_scheduler_state_status_retry
    ON scheduler_state(scheduling_status, next_retry_at);

CREATE INDEX IF NOT EXISTS idx_scheduler_state_placement
    ON scheduler_state(current_placement_id);