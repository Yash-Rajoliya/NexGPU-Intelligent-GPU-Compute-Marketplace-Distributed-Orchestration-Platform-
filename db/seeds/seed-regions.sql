INSERT INTO regions (
    id,
    code,
    display_name,
    geo_zone,
    latency_tier,
    spot_enabled,
    is_active
)
VALUES
    (
        '44444444-4444-4444-8444-444444444401',
        'us-east-1',
        'US East (N. Virginia)',
        'north-america',
        'tier-1',
        TRUE,
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444402',
        'us-west-2',
        'US West (Oregon)',
        'north-america',
        'tier-1',
        TRUE,
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444403',
        'eu-central-1',
        'EU Central (Frankfurt)',
        'europe',
        'tier-1',
        TRUE,
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444404',
        'ap-south-1',
        'Asia Pacific (Mumbai)',
        'asia-pacific',
        'tier-2',
        TRUE,
        TRUE
    )
ON CONFLICT (code) DO UPDATE
SET
    display_name = EXCLUDED.display_name,
    geo_zone = EXCLUDED.geo_zone,
    latency_tier = EXCLUDED.latency_tier,
    spot_enabled = EXCLUDED.spot_enabled,
    is_active = EXCLUDED.is_active,
    updated_at = NOW();

INSERT INTO availability_zones (
    id,
    region_id,
    code,
    display_name,
    is_active
)
VALUES
    (
        '44444444-4444-4444-8444-444444444501',
        '44444444-4444-4444-8444-444444444401',
        'us-east-1a',
        'US East 1a',
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444502',
        '44444444-4444-4444-8444-444444444401',
        'us-east-1b',
        'US East 1b',
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444503',
        '44444444-4444-4444-8444-444444444402',
        'us-west-2a',
        'US West 2a',
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444504',
        '44444444-4444-4444-8444-444444444403',
        'eu-central-1a',
        'EU Central 1a',
        TRUE
    ),
    (
        '44444444-4444-4444-8444-444444444505',
        '44444444-4444-4444-8444-444444444404',
        'ap-south-1a',
        'Asia Pacific South 1a',
        TRUE
    )
ON CONFLICT (code) DO UPDATE
SET
    region_id = EXCLUDED.region_id,
    display_name = EXCLUDED.display_name,
    is_active = EXCLUDED.is_active,
    updated_at = NOW();