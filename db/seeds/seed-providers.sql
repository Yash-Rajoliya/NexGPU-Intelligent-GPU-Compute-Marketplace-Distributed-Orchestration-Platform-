INSERT INTO providers (
    provider_id,
    provider_key,
    name,
    status,
    trust_level,
    endpoint,
    region,
    capabilities,
    metadata,
    last_heartbeat_at
)
VALUES
    (
        '33333333-3333-4333-8333-333333333301',
        'coreweave-style-us-east',
        'Aether Compute US-East',
        'ACTIVE',
        'VERIFIED',
        'https://agent.us-east.aether-compute.local:9443',
        'us-east-1',
        '{"nvlink":true,"mig":true,"spot_preemption":true,"checkpoint_acceleration":true}'::jsonb,
        '{"sla_uptime_target":99.9,"tier":"tier-1"}'::jsonb,
        NOW()
    ),
    (
        '33333333-3333-4333-8333-333333333302',
        'pacific-gpu-cloud-us-west',
        'Pacific GPU Cloud West',
        'ACTIVE',
        'TRUSTED',
        'https://agent.us-west.pacific-gpu.local:9443',
        'us-west-2',
        '{"nvlink":true,"mig":true,"spot_preemption":true,"checkpoint_acceleration":true}'::jsonb,
        '{"sla_uptime_target":99.5,"tier":"tier-1"}'::jsonb,
        NOW()
    ),
    (
        '33333333-3333-4333-8333-333333333303',
        'rhein-ai-datacenter-eu',
        'Rhein AI Datacenter',
        'ACTIVE',
        'VERIFIED',
        'https://agent.eu-central.rhein-ai.local:9443',
        'eu-central-1',
        '{"nvlink":true,"mig":false,"spot_preemption":true,"checkpoint_acceleration":true}'::jsonb,
        '{"sla_uptime_target":99.9,"tier":"tier-1"}'::jsonb,
        NOW()
    ),
    (
        '33333333-3333-4333-8333-333333333304',
        'deccan-tensor-grid-ap',
        'Deccan Tensor Grid',
        'DEGRADED',
        'STANDARD',
        'https://agent.ap-south.deccan-grid.local:9443',
        'ap-south-1',
        '{"nvlink":false,"mig":true,"spot_preemption":true,"checkpoint_acceleration":false}'::jsonb,
        '{"sla_uptime_target":99.0,"tier":"tier-2","degraded_reason":"thermal throttling on one rack"}'::jsonb,
        NOW() - INTERVAL '30 seconds'
    )
ON CONFLICT (provider_key) DO UPDATE
SET
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    trust_level = EXCLUDED.trust_level,
    endpoint = EXCLUDED.endpoint,
    region = EXCLUDED.region,
    capabilities = EXCLUDED.capabilities,
    metadata = EXCLUDED.metadata,
    last_heartbeat_at = EXCLUDED.last_heartbeat_at,
    updated_at = NOW();