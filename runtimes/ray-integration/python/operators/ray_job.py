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
        if not isinstance(job_spec, dict):
            raise ValueError("job_spec must be a mapping")

        job_id = str(job_spec.get("job_id") or "").strip()
        if not job_id:
            raise ValueError("job_spec.job_id is required")

        entrypoint = str(job_spec.get("entrypoint") or "python main.py").strip()
        if not entrypoint:
            raise ValueError("job_spec.entrypoint must not be blank")

        gpu_count = max(1, int(job_spec.get("gpu_count", 1)))
        vram_per_gpu_mb = max(1024, int(job_spec.get("vram_per_gpu_mb", 40960)))
        placement_strategy = str(job_spec.get("placement_strategy") or "STRICT_PACK").strip().upper()
        max_retries = max(0, int(job_spec.get("max_retries", 3)))
        raw_env = job_spec.get("runtime_env")
        runtime_env = dict(raw_env) if isinstance(raw_env, dict) else {}

        req = DistributedJobRequest(
            job_id=job_id,
            entrypoint=entrypoint,
            gpu_count=gpu_count,
            vram_per_gpu_mb=vram_per_gpu_mb,
            placement_strategy=placement_strategy,
            max_retries=max_retries,
            runtime_env=runtime_env,
        )
        return self.launcher.launch(req, simulated_errors=simulated_errors)