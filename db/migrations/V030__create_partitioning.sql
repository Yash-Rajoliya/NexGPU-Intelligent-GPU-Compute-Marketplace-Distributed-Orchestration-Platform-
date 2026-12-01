-- High-volume operational tables are partitioned by event/record time.
-- Partition creation is intentionally explicit so production retention
-- automation can create/drop partitions according to the deployment policy.

ALTER TABLE usage_records
    PARTITION BY RANGE (recorded_at);

ALTER TABLE audit_logs
    PARTITION BY RANGE (occurred_at);

ALTER TABLE outbox_events
    PARTITION BY RANGE (created_at);

CREATE TABLE IF NOT EXISTS usage_records_default
    PARTITION OF usage_records DEFAULT;

CREATE TABLE IF NOT EXISTS audit_logs_default
    PARTITION OF audit_logs DEFAULT;

CREATE TABLE IF NOT EXISTS outbox_events_default
    PARTITION OF outbox_events DEFAULT;