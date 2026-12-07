from pathlib import Path

from dgcm_ray.checkpoint_hook import CheckpointHook
from dgcm_ray.failure_handler import FailureAction, RayFailureHandler


def test_checkpoint_persistence_and_failure_recovery_policy(tmp_path: Path):
    hook = CheckpointHook(checkpoint_dir=str(tmp_path))
    ckpt = hook.on_step_checkpoint(
        job_id="ray-job-9",
        step=250,
        state_payload={"loss": 0.42, "epoch": 2},
    )
    assert Path(ckpt.artifact_path).exists()
    assert hook.verify_checkpoint(ckpt) is True
    latest = hook.latest_checkpoint("ray-job-9")
    assert latest is not None
    assert latest.checkpoint_id == "ray-job-9-step-250"

    # Overwriting same step updates idempotently without duplicating history
    updated = hook.on_step_checkpoint(
        job_id="ray-job-9",
        step=250,
        state_payload={"loss": 0.31, "epoch": 2},
    )
    assert len(hook.history["ray-job-9"]) == 1
    assert updated.checksum != ckpt.checksum

    # Corrupted checkpoint artifact is skipped by latest_checkpoint
    Path(updated.artifact_path).write_bytes(b"corrupted-bytes")
    assert hook.verify_checkpoint(updated) is False
    assert hook.latest_checkpoint("ray-job-9") is None

    handler = RayFailureHandler(max_retries=3)
    d1 = handler.handle_failure(
        "ray-job-9",
        attempt=1,
        error_type="NODE_LOST",
        latest_checkpoint_id=ckpt.checkpoint_id,
    )
    assert d1.action == FailureAction.RESCHEDULE_CLUSTER
    assert d1.restore_checkpoint_id == ckpt.checkpoint_id

    d2 = handler.handle_failure(
        "ray-job-9",
        attempt=3,
        error_type="OOM",
        latest_checkpoint_id=ckpt.checkpoint_id,
    )
    assert d2.action == FailureAction.FAIL_PERMANENT