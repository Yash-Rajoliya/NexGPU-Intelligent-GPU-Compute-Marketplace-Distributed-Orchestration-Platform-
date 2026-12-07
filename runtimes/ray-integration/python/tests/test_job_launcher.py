from pathlib import Path

from dgcm_ray.checkpoint_hook import CheckpointHook
from dgcm_ray.cluster_manager import RayClusterManager, RayClusterSpec
from dgcm_ray.failure_handler import RayFailureHandler
from dgcm_ray.job_launcher import DistributedJobRequest, RayJobLauncher
from dgcm_ray.resource_manager import RayResourceManager
from operators.ray_cluster import RayClusterOperator
from operators.ray_job import RayJobOperator


def test_job_launcher_and_operators_end_to_end(tmp_path: Path):
    cluster_op = RayClusterOperator(
        RayClusterSpec(
            cluster_id="ray-e2e",
            min_workers=1,
            max_workers=2,
            gpus_per_worker=4,
            vram_per_gpu_mb=81920,
        )
    )
    cluster_op.reconcile(desired_workers=1)

    res_mgr = RayResourceManager(cluster_op.manager)
    ckpt_hook = CheckpointHook(checkpoint_dir=str(tmp_path))
    launcher = RayJobLauncher(
        resource_manager=res_mgr,
        checkpoint_hook=ckpt_hook,
        failure_handler=RayFailureHandler(max_retries=3),
    )
    job_op = RayJobOperator(launcher)

    result = job_op.submit_job(
        {
            "job_id": "dist-train-01",
            "entrypoint": "python distributed_train.py",
            "gpu_count": 2,
            "vram_per_gpu_mb": 40960,
        },
        simulated_errors=["PREEMPTED"],
    )

    assert result.status == "SUCCEEDED"
    assert result.attempts == 2
    assert result.checkpoint_id == "dist-train-01-step-200"