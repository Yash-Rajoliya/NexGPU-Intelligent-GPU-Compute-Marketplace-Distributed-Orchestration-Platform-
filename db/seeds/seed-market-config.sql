CREATE TABLE IF NOT EXISTS market_configurations (
    config_key VARCHAR(128) PRIMARY KEY,
    config_value JSONB NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO market_configurations (
    config_key,
    config_value,
    description,
    is_active
)
VALUES
    (
        'market.general',
        '{"market_open":true,"maintenance_mode":false,"allow_cross_region_matching":true,"require_verified_payment_method":true}'::jsonb,
        'Core marketplace availability, quotas, and circuit-breaker guardrails',
        TRUE
    ),
    (
        'auction.defaults',
        '{"default_mechanism":"continuous-double-auction","supported_mechanisms":["continuous-double-auction","sealed-bid-uniform-price","spot-dutch"],"round_duration_seconds":30,"clearing_interval_seconds":5,"min_fill_fraction":0.25}'::jsonb,
        'Auction clearing intervals, supported mechanisms, and partial-fill rules',
        TRUE
    ),
    (
        'pricing.model',
        '{"model":"hybrid-utilization-auction","ema_alpha":0.25,"min_price_multiplier":0.4,"max_price_multiplier":4.0,"spot_discount_factor":0.7,"on_demand_premium_factor":1.15,"surge_utilization_threshold_pct":85.0,"max_surge_multiplier":2.5}'::jsonb,
        'Dynamic GPU pricing multipliers, spot discounts, and surge caps',
        TRUE
    ),
    (
        'scheduler.policies',
        '{"default_strategy":"binpack-topology-aware","gang_scheduling_enabled":true,"gang_wait_timeout_seconds":120,"graceful_preemption_timeout_seconds":45}'::jsonb,
        'Scheduler placement strategies, gang scheduling, and preemption grace period',
        TRUE
    ),
    (
        'checkpoint.defaults',
        '{"default_interval_seconds":300,"min_interval_seconds":30,"max_interval_seconds":3600,"preemption_grace_period_seconds":45,"compression":"zstd","checksum_algorithm":"sha256"}'::jsonb,
        'Checkpoint cadence bounds, compression, and integrity verification defaults',
        TRUE
    )
ON CONFLICT (config_key) DO UPDATE
SET
    config_value = EXCLUDED.config_value,
    description = EXCLUDED.description,
    is_active = EXCLUDED.is_active,
    updated_at = NOW();