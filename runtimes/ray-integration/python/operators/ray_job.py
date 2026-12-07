from __future__ import annotations

from typing import Any

from dgcm_ray.job_launcher import DistributedJobRequest, DistributedJobResult, RayJobLauncher


class RayJobOperator:
    def __init__(self, launcher: RayJobLauncher) -> None:
        self.launcher = launcher

    def submit_job(
        self,
        job_spec: dict[str, Any],
        simulated_errors: list[str] | None = None,
    ) -> DistributedJobResult:
        req = DistributedJobRequest(
            job_id=str(job_spec["job_id"]),
            entrypoint=str(job_spec.get("entrypoint", "python main.py")),
            gpu_count=int(job_spec.get("gpu_count", 1)),
            vram_per_gpu_mb=int(job_spec.get("vram_per_gpu_mb", 40960)),
            placement_strategy=str(job_spec.get("placement_strategy", "STRICT_PACK")),
            max_retries=int(job_spec.get("max_retries", 3)),
            runtime_env=dict(job_spec.get("runtime_env") or {}),
        )
        return self.launcher.launch(req, simulated_errors=simulated_errors)