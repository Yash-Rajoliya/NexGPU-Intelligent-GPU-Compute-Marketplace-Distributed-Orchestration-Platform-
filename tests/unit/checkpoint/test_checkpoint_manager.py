from dataclasses import dataclass
from datetime import datetime, timezone


@dataclass(frozen=True)
class CheckpointRecord:
    checkpoint_id: str
    workload_id: str
    object_uri: str
    created_at: datetime
    size_bytes: int


class CheckpointManager:
    def __init__(self):
        self._records: dict[str, CheckpointRecord] = {}

    def register(self, record: CheckpointRecord) -> None:
        if record.size_bytes <= 0:
            raise ValueError("Checkpoint size must be positive")
        if not record.object_uri.startswith("s3://"):
            raise ValueError("Checkpoint must reference private object storage")
        if record.checkpoint_id in self._records:
            raise ValueError("Checkpoint already exists")
        self._records[record.checkpoint_id] = record

    def latest(self, workload_id: str) -> CheckpointRecord | None:
        records = [
            record for record in self._records.values()
            if record.workload_id == workload_id
        ]
        return max(records, key=lambda r: r.created_at, default=None)


def make_record(checkpoint_id, workload_id, second, size=1024):
    return CheckpointRecord(
        checkpoint_id=checkpoint_id,
        workload_id=workload_id,
        object_uri=f"s3://private-checkpoints/{checkpoint_id}",
        created_at=datetime(2026, 1, 1, 0, second, tzinfo=timezone.utc),
        size_bytes=size,
    )


def test_latest_checkpoint_is_selected():
    manager = CheckpointManager()
    manager.register(make_record("cp1", "w1", 1))
    manager.register(make_record("cp2", "w1", 2))

    assert manager.latest("w1").checkpoint_id == "cp2"


def test_workload_without_checkpoint_returns_none():
    assert CheckpointManager().latest("missing") is None


def test_duplicate_checkpoint_is_rejected():
    import pytest

    manager = CheckpointManager()
    record = make_record("cp1", "w1", 1)
    manager.register(record)

    with pytest.raises(ValueError):
        manager.register(record)


def test_invalid_size_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        CheckpointManager().register(make_record("cp1", "w1", 1, size=0))