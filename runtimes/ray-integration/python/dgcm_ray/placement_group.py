from __future__ import annotations

from dataclasses import dataclass, field

from dgcm_ray.cluster_manager import RayClusterManager


@dataclass(frozen=True)
class PlacementSlot:
    bundle_index: int
    node_id: str
    gpus: int
    vram_mb: int


@dataclass(frozen=True)
class PlacementGroupPlan:
    pg_id: str
    strategy: str
    slots: list[PlacementSlot] = field(default_factory=list)

    @property
    def total_gpus(self) -> int:
        return sum(s.gpus for s in self.slots)

    @property
    def total_vram_mb(self) -> int:
        return sum(s.vram_mb for s in self.slots)


class PlacementGroupPlanner:
    def plan(
        self,
        pg_id: str,
        cluster_manager: RayClusterManager,
        num_bundles: int,
        gpus_per_bundle: int,
        vram_per_gpu_mb: int,
        strategy: str = "STRICT_PACK",
    ) -> PlacementGroupPlan:
        if num_bundles <= 0 or gpus_per_bundle <= 0:
            raise ValueError("num_bundles and gpus_per_bundle must be positive")

        healthy_nodes = [n for n in cluster_manager.nodes.values() if n.healthy]
        slots: list[PlacementSlot] = []
        remaining_per_node = {n.node_id: n.free_gpus for n in healthy_nodes}
        per_bundle_vram = gpus_per_bundle * max(1024, int(vram_per_gpu_mb))

        norm_strategy = (strategy or "STRICT_PACK").upper()

        if norm_strategy == "STRICT_PACK":
            for node in healthy_nodes:
                while remaining_per_node[node.node_id] >= gpus_per_bundle and len(slots) < num_bundles:
                    remaining_per_node[node.node_id] -= gpus_per_bundle
                    slots.append(
                        PlacementSlot(
                            bundle_index=len(slots),
                            node_id=node.node_id,
                            gpus=gpus_per_bundle,
                            vram_mb=per_bundle_vram,
                        )
                    )
        else:
            node_idx = 0
            while len(slots) < num_bundles and healthy_nodes:
                node = healthy_nodes[node_idx % len(healthy_nodes)]
                node_idx += 1
                if remaining_per_node[node.node_id] >= gpus_per_bundle:
                    remaining_per_node[node.node_id] -= gpus_per_bundle
                    slots.append(
                        PlacementSlot(
                            bundle_index=len(slots),
                            node_id=node.node_id,
                            gpus=gpus_per_bundle,
                            vram_mb=per_bundle_vram,
                        )
                    )
                if node_idx > len(healthy_nodes) * (num_bundles + 1):
                    break

        if len(slots) < num_bundles:
            raise RuntimeError(
                f"unable to place all {num_bundles} bundles for placement group {pg_id} (placed={len(slots)})"
            )

        return PlacementGroupPlan(pg_id=pg_id, strategy=norm_strategy, slots=slots)