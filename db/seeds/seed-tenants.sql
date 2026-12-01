INSERT INTO tenants (
    tenant_id,
    tenant_key,
    name,
    status,
    billing_email,
    default_currency,
    metadata
)
VALUES
    (
        '11111111-1111-4111-8111-111111111101',
        'acme-ai-labs',
        'Acme AI Labs',
        'ACTIVE',
        'billing@acme-ai-labs.example.com',
        'USD',
        '{"tier":"enterprise","quota_gpus":256,"environment":"dev"}'::jsonb
    ),
    (
        '11111111-1111-4111-8111-111111111102',
        'nebula-inference',
        'Nebula Inference Systems',
        'ACTIVE',
        'finance@nebula-inference.example.com',
        'USD',
        '{"tier":"growth","quota_gpus":128,"environment":"dev"}'::jsonb
    ),
    (
        '11111111-1111-4111-8111-111111111103',
        'kestrel-research',
        'Kestrel Foundation Research',
        'ACTIVE',
        'accounts@kestrel-research.example.com',
        'EUR',
        '{"tier":"research","quota_gpus":64,"environment":"dev"}'::jsonb
    ),
    (
        '11111111-1111-4111-8111-111111111104',
        'sandbox-eval-org',
        'Sandbox Evaluation Org',
        'SUSPENDED',
        'ops@sandbox-eval.example.com',
        'USD',
        '{"tier":"trial","quota_gpus":16,"environment":"dev"}'::jsonb
    )
ON CONFLICT (tenant_key) DO UPDATE
SET
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    billing_email = EXCLUDED.billing_email,
    default_currency = EXCLUDED.default_currency,
    metadata = EXCLUDED.metadata,
    updated_at = NOW();