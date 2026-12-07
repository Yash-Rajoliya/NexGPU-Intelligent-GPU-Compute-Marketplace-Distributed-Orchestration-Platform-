from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime, timezone
from typing import Any


@dataclass
class ClusterNode:
    node_id: str
    group_name: str
    gpu_model: str
    total_gpus: int
    free_gpus: int
    total_vram_mb: int
    free_vram_mb: int
    healthy: bool = True


@dataclass
class RayClusterSpec:
    cluster_id: str
    namespace: str = "dgcm-workloads"
    head_address: str = "ray://127.0.0.1:10001"
    min_workers: int = 1
    max_workers: int = 8
    gpus_per_worker: int = 4
    gpu_model: str = "H100-SXM5"
    vram_per_gpu_mb: int = 81920


class RayClusterManager:
    def __init__(self, spec: RayClusterSpec) -> None:
        self.spec = spec
        self.status: str = "PROVISIONING"
        self.created_at: datetime = datetime.now(timezone.utc)
        self.updated_at: datetime = self.created_at
        self.nodes: dict[str, ClusterNode] = {}

    def start_cluster(self) -> dict[str, Any]:
        self.status = "RUNNING"
        self.updated_at = datetime.now(timezone.utc)
        if not self.nodes:
            for idx in range(max(1, self.spec.min_workers)):
                node_id = f"{self.spec.cluster_id}-worker-{idx}"
                self.nodes[node_id] = ClusterNode(
                    node_id=node_id,
                    group_name="gpu-workers",
                    gpu_model=self.spec.gpu_model,
                    total_gpus=self.spec.gpus_per_worker,
                    free_gpus=self.spec.gpus_per_worker,
                    total_vram_mb=self.spec.gpus_per_worker * self.spec.vram_per_gpu_mb,
                    free_vram_mb=self.spec.gpus_per_worker * self.spec.vram_per_gpu_mb,
                    healthy=True,
                )
        return self.snapshot()

    def scale_workers(self, target_workers: int) -> dict[str, Any]:
        clamped = max(0, min(self.spec.max_workers, int(target_workers)))
        current_ids = sorted(self.nodes.keys())

        if clamped < len(current_ids):
            for node_id in current_ids[clamped:]:
                del self.nodes[node_id]
        elif clamped > len(current_ids):
            for idx in range(len(current_ids), clamped):
                node_id = f"{self.spec.cluster_id}-worker-{idx}"
                while node_id in self.nodes:
                    idx += 1
                    node_id = f"{self.spec.cluster_id}-worker-{idx}"
                self.nodes[node_id] = ClusterNode(
                    node_id=node_id,
                    group_name="gpu-workers",
                    gpu_model=self.spec.gpu_model,
                    total_gpus=self.spec.gpus_per_worker,
                    free_gpus=self.spec.gpus_per_worker,
                    total_vram_mb=self.spec.gpus_per_worker * self.spec.vram_per_gpu_mb,
                    free_vram_mb=self.spec.gpus_per_worker * self.spec.vram_per_gpu_mb,
                    healthy=True,
                )

        self.updated_at = datetime.now(timezone.utc)
        return self.snapshot()

    def mark_node_health(self, node_id: str, healthy: bool) -> bool:
        node = self.nodes.get(node_id)
        if node is None:
            return False
        node.healthy = healthy
        self.updated_at = datetime.now(timezone.utc)
        return True

    def total_available_gpus(self) -> int:
        return sum(n.free_gpus for n in self.nodes.values() if n.healthy)

    def snapshot(self) -> dict[str, Any]:
        healthy_nodes = [n for n in self.nodes.values() if n.healthy]
        return {
            "cluster_id": self.spec.cluster_id,
            "namespace": self.spec.namespace,
            "head_address": self.spec.head_address,
            "status": self.status,
            "worker_count": len(self.nodes),
            "healthy_worker_count": len(healthy_nodes),
            "total_gpus": sum(n.total_gpus for n in healthy_nodes),
            "free_gpus": sum(n.free_gpus for n in healthy_nodes),
            "total_vram_mb": sum(n.total_vram_mb for n in healthy_nodes),
            "free_vram_mb": sum(n.free_vram_mb for n in healthy_nodes),
            "updated_at": self.updated_at.isoformat(),
            "nodes": field_list(self.nodes),
        }


def field_list(nodes: dict[str, ClusterNode]) -> list[dict[str, Any]]:
    return [
        {
            "node_id": n.node_id,
            "group_name": n.group_name,
            "gpu_model": n.gpu_model,
            "total_gpus": n.total_gpus,
            "free_gpus": n.free_gpus,
            "total_vram_mb": n.total_vram_mb,
            "free_vram_mb": n.free_vram_mb,
            "healthy": n.healthy,
        }
        for n in nodes.values()
    ]