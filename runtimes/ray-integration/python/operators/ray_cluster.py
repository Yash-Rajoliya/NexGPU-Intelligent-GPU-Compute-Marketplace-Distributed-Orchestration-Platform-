from __future__ import annotations

from typing import Any

from dgcm_ray.cluster_manager import RayClusterManager, RayClusterSpec


class RayClusterOperator:
    def __init__(self, spec: RayClusterSpec) -> None:
        self.manager = RayClusterManager(spec)

    def reconcile(self, desired_workers: int | None = None) -> dict[str, Any]:
        if self.manager.status != "RUNNING":
            self.manager.start_cluster()
        if desired_workers is not None:
            return self.manager.scale_workers(desired_workers)
        return self.manager.snapshot()

    def teardown(self) -> dict[str, Any]:
        self.manager.scale_workers(0)
        self.manager.status = "STOPPED"
        return self.manager.snapshot()