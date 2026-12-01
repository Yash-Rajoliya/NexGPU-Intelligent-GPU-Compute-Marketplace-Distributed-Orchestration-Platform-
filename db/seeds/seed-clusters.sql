INSERT INTO clusters (
    cluster_id,
    provider_id,
    cluster_key,
    name,
    region,
    availability_zone,
    status,
    total_gpu_count,
    available_gpu_count,
    metadata
)
VALUES
    (
        '55555555-5555-4555-8555-555555555501',
        '33333333-3333-4333-8333-333333333301',
        'aether-use1-h100-pod1',
        'Aether US-East H100 Pod 1',
        'us-east-1',
        'us-east-1a',
        'ACTIVE',
        64,
        48,
        '{"primary_gpu_sku":"nvidia-h100-sxm5-80gb","interconnect":"nvlink-4","gang_scheduling":true}'::jsonb
    ),
    (
        '55555555-5555-4555-8555-555555555502',
        '33333333-3333-4333-8333-333333333301',
        'aether-use1-a100-pod2',
        'Aether US-East A100 Pod 2',
        'us-east-1',
        'us-east-1b',
        'ACTIVE',
        64,
        56,
        '{"primary_gpu_sku":"nvidia-a100-sxm4-80gb","interconnect":"nvlink-3","gang_scheduling":true}'::jsonb
    ),
    (
        '55555555-5555-4555-8555-555555555503',
        '33333333-3333-4333-8333-333333333302',
        'pacific-usw2-h100-pod1',
        'Pacific US-West H100 Pod 1',
        'us-west-2',
        'us-west-2a',
        'ACTIVE',
        32,
        24,
        '{"primary_gpu_sku":"nvidia-h100-pcie-80gb","interconnect":"pcie-gen5","gang_scheduling":true}'::jsonb
    ),
    (
        '55555555-5555-4555-8555-555555555504',
        '33333333-3333-4333-8333-333333333303',
        'rhein-euc1-a100-pod1',
        'Rhein EU-Central A100 Pod 1',
        'eu-central-1',
        'eu-central-1a',
        'ACTIVE',
        32,
        28,
        '{"primary_gpu_sku":"nvidia-a100-sxm4-80gb","interconnect":"nvlink-3","gang_scheduling":true}'::jsonb
    ),
    (
        '55555555-5555-4555-8555-555555555505',
        '33333333-3333-4333-8333-333333333304',
        'deccan-aps1-l40s-pod1',
        'Deccan AP-South L40S Pod 1',
        'ap-south-1',
        'ap-south-1a',
        'DEGRADED',
        16,
        10,
        '{"primary_gpu_sku":"nvidia-l40s-48gb","interconnect":"pcie-gen4","gang_scheduling":false}'::jsonb
    )
ON CONFLICT (cluster_key) DO UPDATE
SET
    provider_id = EXCLUDED.provider_id,
    name = EXCLUDED.name,
    region = EXCLUDED.region,
    availability_zone = EXCLUDED.availability_zone,
    status = EXCLUDED.status,
    total_gpu_count = EXCLUDED.total_gpu_count,
    available_gpu_count = EXCLUDED.available_gpu_count,
    metadata = EXCLUDED.metadata,
    updated_at = NOW();