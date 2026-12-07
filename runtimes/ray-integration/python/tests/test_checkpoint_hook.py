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
    assert hook.latest_checkpoint("ray-job-9").checkpoint_id == "ray-job-9-step-250"

    handler = RayFailureHandler(max_retries=3)
    d1 = handler.handle_failure("ray-job-9", attempt=1, error_type="NODE_LOST", latest_checkpoint_id=ckpt.checkpoint_id)
    assert d1.action == FailureAction.RESCHEDULE_CLUSTER
    assert d1.restore_checkpoint_id == ckpt.checkpoint_id

    d2 = handler.handle_failure("ray-job-9", attempt=3, error_type="OOM", latest_checkpoint_id=ckpt.checkpoint_id)
    assert d2.action == FailureAction.FAIL_PERMANENT