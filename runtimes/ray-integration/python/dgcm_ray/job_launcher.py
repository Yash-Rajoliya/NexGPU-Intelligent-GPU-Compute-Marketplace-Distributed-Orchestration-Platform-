from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime, timezone
from typing import Any

from dgcm_ray.checkpoint_hook import CheckpointHook
from dgcm_ray.failure_handler import FailureAction, RayFailureHandler
from dgcm_ray.placement_group import PlacementGroupPlanner
from dgcm_ray.resource_manager import RayResourceManager


@dataclass
class DistributedJobRequest:
    job_id: str
    entrypoint: str
    gpu_count: int = 1
    vram_per_gpu_mb: int = 40960
    placement_strategy: str = "STRICT_PACK"
    max_retries: int = 3
    runtime_env: dict[str, Any] = field(default_factory=dict)


@dataclass
class DistributedJobResult:
    job_id: str
    status: str
    attempts: int
    allocation_id: str | None
    placement_group_id: str | None
    checkpoint_id: str | None
    launched_at: datetime
    message: str


class RayJobLauncher:
    def __init__(
        self,
        resource_manager: RayResourceManager,
        placement_planner: PlacementGroupPlanner | None = None,
        checkpoint_hook: CheckpointHook | None = None,
        failure_handler: RayFailureHandler | None = None,
    ) -> None:
        self.resource_manager = resource_manager
        self.placement_planner = placement_planner or PlacementGroupPlanner()
        self.checkpoint_hook = checkpoint_hook or CheckpointHook()
        self.failure_handler = failure_handler or RayFailureHandler(max_retries=3)
        self.jobs: dict[str, DistributedJobResult] = {}

    def launch(
        self,
        request: DistributedJobRequest,
        simulated_errors: list[str] | None = None,
    ) -> DistributedJobResult:
        if not request.job_id or not request.job_id.strip():
            raise ValueError("job_id is required")
        if not request.entrypoint or not request.entrypoint.strip():
            raise ValueError("entrypoint is required")

        errors = list(simulated_errors or [])
        attempts = 0
        latest_ckpt = self.checkpoint_hook.latest_checkpoint(request.job_id)
        ckpt_id = latest_ckpt.checkpoint_id if latest_ckpt else None

        handler = self.failure_handler
        if request.max_retries >= 0 and handler.max_retries != request.max_retries:
            handler = RayFailureHandler(max_retries=request.max_retries)

        while True:
            attempts += 1
            alloc = self.resource_manager.allocate(
                job_id=request.job_id,
                gpu_count=request.gpu_count,
                vram_per_gpu_mb=request.vram_per_gpu_mb,
            )
            try:
                pg = self.placement_planner.plan(
                    pg_id=f"pg-{request.job_id}-{attempts}",
                    cluster_manager=self.resource_manager.cluster_manager,
                    num_bundles=1,
                    gpus_per_bundle=request.gpu_count,
                    vram_per_gpu_mb=request.vram_per_gpu_mb,
                    strategy=request.placement_strategy,
                )
            except Exception:
                self.resource_manager.release(alloc.allocation_id)
                raise

            if errors:
                err_type = errors.pop(0)
                self.resource_manager.release(alloc.allocation_id)
                decision = handler.handle_failure(
                    job_id=request.job_id,
                    attempt=attempts,
                    error_type=err_type,
                    latest_checkpoint_id=ckpt_id,
                )
                if decision.action == FailureAction.FAIL_PERMANENT:
                    failed_res = DistributedJobResult(
                        job_id=request.job_id,
                        status="FAILED",
                        attempts=attempts,
                        allocation_id=None,
                        placement_group_id=pg.pg_id,
                        checkpoint_id=ckpt_id,
                        launched_at=datetime.now(timezone.utc),
                        message=decision.reason,
                    )
                    self.jobs[request.job_id] = failed_res
                    return failed_res
                continue

            try:
                saved = self.checkpoint_hook.on_step_checkpoint(
                    job_id=request.job_id,
                    step=attempts * 100,
                    state_payload={
                        "entrypoint": request.entrypoint,
                        "pg_id": pg.pg_id,
                        "restored_from": ckpt_id,
                    },
                )
                ckpt_id = saved.checkpoint_id
            except Exception:
                self.resource_manager.release(alloc.allocation_id)
                raise

            res = DistributedJobResult(
                job_id=request.job_id,
                status="SUCCEEDED",
                attempts=attempts,
                allocation_id=alloc.allocation_id,
                placement_group_id=pg.pg_id,
                checkpoint_id=saved.checkpoint_id,
                launched_at=datetime.now(timezone.utc),
                message=f"executed {request.entrypoint} on placement group {pg.pg_id}",
            )
            self.jobs[request.job_id] = res
            return res