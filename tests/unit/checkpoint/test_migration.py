from dataclasses import dataclass


@dataclass(frozen=True)
class CheckpointLocation:
    region: str
    object_uri: str
    size_bytes: int


def plan_migration(
    source: CheckpointLocation,
    target_region: str,
    target_supports_gpu: bool,
    max_checkpoint_bytes: int,
) -> dict:
    if source.size_bytes <= 0:
        raise ValueError("Invalid checkpoint size")
    if source.size_bytes > max_checkpoint_bytes:
        raise ValueError("Checkpoint exceeds migration limit")
    if not target_supports_gpu:
        raise ValueError("Target does not support the workload GPU")

    return {
        "source_region": source.region,
        "target_region": target_region,
        "requires_transfer": source.region != target_region,
        "checkpoint_uri": source.object_uri,
    }


def test_cross_region_migration_requires_transfer():
    plan = plan_migration(
        CheckpointLocation("region-a", "s3://bucket/cp1", 4096),
        "region-b",
        True,
        1_000_000,
    )

    assert plan["requires_transfer"] is True
    assert plan["target_region"] == "region-b"


def test_same_region_migration_does_not_require_cross_region_transfer():
    plan = plan_migration(
        CheckpointLocation("region-a", "s3://bucket/cp1", 4096),
        "region-a",
        True,
        1_000_000,
    )

    assert plan["requires_transfer"] is False


def test_unsupported_target_gpu_is_rejected():
    import pytest

    with pytest.raises(ValueError, match="GPU"):
        plan_migration(
            CheckpointLocation("region-a", "s3://bucket/cp1", 4096),
            "region-b",
            False,
            1_000_000,
        )


def test_checkpoint_size_limit_is_enforced():
    import pytest

    with pytest.raises(ValueError, match="limit"):
        plan_migration(
            CheckpointLocation("region-a", "s3://bucket/cp1", 500),
            "region-b",
            True,
            100,
        )