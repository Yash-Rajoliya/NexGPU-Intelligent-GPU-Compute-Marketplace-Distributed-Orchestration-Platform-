from dataclasses import dataclass
from uuid import UUID


@dataclass(frozen=True)
class Submission:
    tenant_id: str
    idempotency_key: str
    gpu_count: int
    image: str


class SubmissionRegistry:
    def __init__(self):
        self._keys: dict[tuple[str, str], str] = {}

    def submit(self, request: Submission, workload_id: str) -> str:
        if not request.tenant_id or not request.idempotency_key:
            raise ValueError("Tenant and idempotency key are required")
        if request.gpu_count <= 0:
            raise ValueError("gpu_count must be positive")
        if not request.image:
            raise ValueError("image is required")

        key = (request.tenant_id, request.idempotency_key)
        if key in self._keys:
            return self._keys[key]

        # Require caller-supplied workload IDs to be valid UUIDs.
        UUID(workload_id)
        self._keys[key] = workload_id
        return workload_id


def test_repeated_submission_is_idempotent():
    registry = SubmissionRegistry()
    request = Submission("tenant-a", "request-1", 2, "registry.example/ml:1")
    workload_id = "00000000-0000-0000-0000-000000000001"

    first = registry.submit(request, workload_id)
    second = registry.submit(request, "00000000-0000-0000-0000-000000000002")

    assert first == second


def test_idempotency_key_is_scoped_to_tenant():
    registry = SubmissionRegistry()
    a = Submission("tenant-a", "same-key", 1, "image:v1")
    b = Submission("tenant-b", "same-key", 1, "image:v1")

    assert registry.submit(a, "00000000-0000-0000-0000-000000000001") != (
        registry.submit(b, "00000000-0000-0000-0000-000000000002")
    )


def test_invalid_gpu_count_is_rejected():
    import pytest

    request = Submission("tenant-a", "key", 0, "image:v1")
    with pytest.raises(ValueError):
        SubmissionRegistry().submit(
            request, "00000000-0000-0000-0000-000000000001"
        )