INSERT INTO roles (
    role_id,
    tenant_id,
    role_name,
    description,
    system_role
)
VALUES
(
    '00000000-0000-0000-0000-000000000201',
    NULL,
    'PLATFORM_OPERATOR',
    'Platform-wide operational role.',
    TRUE
),
(
    '00000000-0000-0000-0000-000000000202',
    NULL,
    'TENANT_ADMIN',
    'Tenant administration role.',
    TRUE
),
(
    '00000000-0000-0000-0000-000000000203',
    NULL,
    'TENANT_USER',
    'Standard tenant workload user.',
    TRUE
),
(
    '00000000-0000-0000-0000-000000000204',
    NULL,
    'PROVIDER_OPERATOR',
    'Provider infrastructure operator.',
    TRUE
)
ON CONFLICT (role_id) DO NOTHING;

INSERT INTO permissions (
    permission_id,
    permission_key,
    resource_type,
    action,
    description
)
VALUES
(
    '00000000-0000-0000-0000-000000000301',
    'workload:create',
    'workload',
    'create',
    'Submit a workload.'
),
(
    '00000000-0000-0000-0000-000000000302',
    'workload:read',
    'workload',
    'read',
    'Read workload state.'
),
(
    '00000000-0000-0000-0000-000000000303',
    'workload:cancel',
    'workload',
    'cancel',
    'Cancel a workload.'
),
(
    '00000000-0000-0000-0000-000000000304',
    'marketplace:read',
    'marketplace',
    'read',
    'Read marketplace capacity and pricing.'
),
(
    '00000000-0000-0000-0000-000000000305',
    'marketplace:bid',
    'marketplace',
    'bid',
    'Submit marketplace bids.'
),
(
    '00000000-0000-0000-0000-000000000306',
    'provider:manage',
    'provider',
    'manage',
    'Manage provider capacity.'
),
(
    '00000000-0000-0000-0000-000000000307',
    'platform:operate',
    'platform',
    'operate',
    'Operate platform resources.'
)
ON CONFLICT (permission_id) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
VALUES
(
    '00000000-0000-0000-0000-000000000201',
    '00000000-0000-0000-0000-000000000307'
),
(
    '00000000-0000-0000-0000-000000000202',
    '00000000-0000-0000-0000-000000000301'
),
(
    '00000000-0000-0000-0000-000000000202',
    '00000000-0000-0000-0000-000000000302'
),
(
    '00000000-0000-0000-0000-000000000202',
    '00000000-0000-0000-0000-000000000303'
),
(
    '00000000-0000-0000-0000-000000000202',
    '00000000-0000-0000-0000-000000000304'
),
(
    '00000000-0000-0000-0000-000000000202',
    '00000000-0000-0000-0000-000000000305'
),
(
    '00000000-0000-0000-0000-000000000203',
    '00000000-0000-0000-0000-000000000301'
),
(
    '00000000-0000-0000-0000-000000000203',
    '00000000-0000-0000-0000-000000000302'
),
(
    '00000000-0000-0000-0000-000000000203',
    '00000000-0000-0000-0000-000000000303'
),
(
    '00000000-0000-0000-0000-000000000203',
    '00000000-0000-0000-0000-000000000304'
),
(
    '00000000-0000-0000-0000-000000000203',
    '00000000-0000-0000-0000-000000000305'
),
(
    '00000000-0000-0000-0000-000000000204',
    '00000000-0000-0000-0000-000000000306'
)
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
VALUES
(
    '00000000-0000-0000-0000-000000000101',
    '00000000-0000-0000-0000-000000000201'
),
(
    '00000000-0000-0000-0000-000000000102',
    '00000000-0000-0000-0000-000000000204'
)
ON CONFLICT DO NOTHING;