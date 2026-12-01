INSERT INTO users (
    user_id,
    tenant_id,
    external_subject,
    email,
    display_name,
    status,
    metadata
)
VALUES
    (
        '22222222-2222-4222-8222-222222222201',
        '11111111-1111-4111-8111-111111111101',
        'auth0|acme-admin-01',
        'admin@acme-ai-labs.example.com',
        'Elena Vance',
        'ACTIVE',
        '{"role":"org_admin","mfa_enabled":true}'::jsonb
    ),
    (
        '22222222-2222-4222-8222-222222222202',
        '11111111-1111-4111-8111-111111111101',
        'auth0|acme-ml-02',
        'ml.lead@acme-ai-labs.example.com',
        'Marcus Chen',
        'ACTIVE',
        '{"role":"workload_operator","default_region":"us-east-1"}'::jsonb
    ),
    (
        '22222222-2222-4222-8222-222222222203',
        '11111111-1111-4111-8111-111111111102',
        'auth0|nebula-ops-01',
        'sre@nebula-inference.example.com',
        'Priya Nair',
        'ACTIVE',
        '{"role":"org_admin","default_region":"us-west-2"}'::jsonb
    ),
    (
        '22222222-2222-4222-8222-222222222204',
        '11111111-1111-4111-8111-111111111103',
        'auth0|kestrel-res-01',
        'researcher@kestrel-research.example.com',
        'Lukas Weber',
        'ACTIVE',
        '{"role":"workload_operator","default_region":"eu-central-1"}'::jsonb
    ),
    (
        '22222222-2222-4222-8222-222222222205',
        '11111111-1111-4111-8111-111111111104',
        'auth0|sandbox-dev-01',
        'dev@sandbox-eval.example.com',
        'Alex Rivera',
        'SUSPENDED',
        '{"role":"member","note":"tenant suspended in dev seed"}'::jsonb
    )
ON CONFLICT (tenant_id, lower(email)) DO UPDATE
SET
    external_subject = EXCLUDED.external_subject,
    display_name = EXCLUDED.display_name,
    status = EXCLUDED.status,
    metadata = EXCLUDED.metadata,
    updated_at = NOW();