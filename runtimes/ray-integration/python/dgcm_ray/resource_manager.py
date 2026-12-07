from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timezone

from dgcm_ray.cluster_manager import RayClusterManager


@dataclass
class ResourceAllocation:
    allocation_id: str
    job_id: str
    node_id: str
    gpu_count: int
    vram_mb: int
    allocated_at: datetime
    released_at: datetime | None = None
    active: bool = True


class RayResourceManager:
    def __init__(self, cluster_manager: RayClusterManager) -> None:
        self.cluster_manager = cluster_manager
        self.allocations: dict[str, ResourceAllocation] = {}

    def allocate(self, job_id: str, gpu_count: int, vram_per_gpu_mb: int) -> ResourceAllocation:
        if not job_id:
            raise ValueError("job_id is required")
        if gpu_count <= 0:
            raise ValueError("gpu_count must be positive")
        per_gpu_vram = max(1024, int(vram_per_gpu_mb))
        total_req_vram = gpu_count * per_gpu_vram

        for node in self.cluster_manager.nodes.values():
            if not node.healthy:
                continue
            if node.free_gpus >= gpu_count and node.free_vram_mb >= total_req_vram:
                node.free_gpus -= gpu_count
                node.free_vram_mb = max(0, node.free_vram_mb - total_req_vram)
                alloc_id = f"alloc-{job_id}"
                alloc = ResourceAllocation(
                    allocation_id=alloc_id,
                    job_id=job_id,
                    node_id=node.node_id,
                    gpu_count=gpu_count,
                    vram_mb=total_req_vram,
                    allocated_at=datetime.now(timezone.utc),
                    active=True,
                )
                self.allocations[alloc_id] = alloc
                return alloc

        raise RuntimeError(
            f"insufficient Ray cluster GPU resources for job={job_id} (gpus={gpu_count}, vram_mb={total_req_vram})"
        )

    def release(self, allocation_id: str) -> bool:
        alloc = self.allocations.get(allocation_id)
        if alloc is None or not alloc.active:
            return False

        node = self.cluster_manager.nodes.get(alloc.node_id)
        if node is not None:
            node.free_gpus = min(node.total_gpus, node.free_gpus + alloc.gpu_count)
            node.free_vram_mb = min(node.total_vram_mb, node.free_vram_mb + alloc.vram_mb)

        alloc.active = False
        alloc.released_at = datetime.now(timezone.utc)
        return True