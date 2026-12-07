from dataclasses import dataclass


@dataclass(frozen=True)
class Principal:
    user_id: str
    tenant_id: str
    roles: frozenset[str]


def authorize(
    principal: Principal,
    required_role: str,
    resource_tenant_id: str,
) -> bool:
    if principal.tenant_id != resource_tenant_id:
        return False
    return required_role in principal.roles or "admin" in principal.roles


def test_user_can_access_resource_in_own_tenant():
    principal = Principal("u1", "tenant-a", frozenset({"workload:read"}))

    assert authorize(principal, "workload:read", "tenant-a") is True


def test_cross_tenant_access_is_denied_even_for_tenant_user():
    principal = Principal("u1", "tenant-a", frozenset({"workload:read"}))

    assert authorize(principal, "workload:read", "tenant-b") is False


def test_missing_permission_is_denied():
    principal = Principal("u1", "tenant-a", frozenset({"workload:read"}))

    assert authorize(principal, "billing:write", "tenant-a") is False


def test_admin_role_is_scoped_to_own_tenant():
    principal = Principal("u1", "tenant-a", frozenset({"admin"}))

    assert authorize(principal, "billing:write", "tenant-a") is True
    assert authorize(principal, "billing:write", "tenant-b") is False