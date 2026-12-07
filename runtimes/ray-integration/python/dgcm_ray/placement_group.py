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
        if not pg_id or not str(pg_id).strip():
            raise ValueError("pg_id is required")
        if num_bundles <= 0 or gpus_per_bundle <= 0:
            raise ValueError("num_bundles and gpus_per_bundle must be positive")
        if vram_per_gpu_mb <= 0:
            raise ValueError("vram_per_gpu_mb must be positive")

        norm_strategy = (strategy or "STRICT_PACK").strip().upper()
        supported_strategies = {"STRICT_PACK", "PACK", "SPREAD", "STRICT_SPREAD"}
        if norm_strategy not in supported_strategies:
            norm_strategy = "STRICT_PACK"

        per_bundle_vram = gpus_per_bundle * int(vram_per_gpu_mb)
        healthy_nodes = [
            n
            for n in cluster_manager.nodes.values()
            if n.healthy and n.free_gpus >= gpus_per_bundle and n.free_vram_mb >= per_bundle_vram
        ]
        remaining_gpus = {n.node_id: n.free_gpus for n in healthy_nodes}
        remaining_vram = {n.node_id: n.free_vram_mb for n in healthy_nodes}
        slots: list[PlacementSlot] = []

        if norm_strategy in {"STRICT_PACK", "PACK"}:
            for node in healthy_nodes:
                while (
                    remaining_gpus[node.node_id] >= gpus_per_bundle
                    and remaining_vram[node.node_id] >= per_bundle_vram
                    and len(slots) < num_bundles
                ):
                    remaining_gpus[node.node_id] -= gpus_per_bundle
                    remaining_vram[node.node_id] -= per_bundle_vram
                    slots.append(
                        PlacementSlot(
                            bundle_index=len(slots),
                            node_id=node.node_id,
                            gpus=gpus_per_bundle,
                            vram_mb=per_bundle_vram,
                        )
                    )
                if norm_strategy == "STRICT_PACK" and len(slots) == num_bundles:
                    break
        else:
            # SPREAD / STRICT_SPREAD distributes bundles across distinct healthy nodes first
            used_in_pass: set[str] = set()
            while len(slots) < num_bundles:
                placed_this_pass = False
                for node in healthy_nodes:
                    nid = node.node_id
                    if norm_strategy == "STRICT_SPREAD" and nid in used_in_pass:
                        continue
                    if remaining_gpus[nid] >= gpus_per_bundle and remaining_vram[nid] >= per_bundle_vram:
                        remaining_gpus[nid] -= gpus_per_bundle
                        remaining_vram[nid] -= per_bundle_vram
                        used_in_pass.add(nid)
                        slots.append(
                            PlacementSlot(
                                bundle_index=len(slots),
                                node_id=nid,
                                gpus=gpus_per_bundle,
                                vram_mb=per_bundle_vram,
                            )
                        )
                        placed_this_pass = True
                        if len(slots) == num_bundles:
                            break
                if not placed_this_pass:
                    if norm_strategy == "SPREAD":
                        used_in_pass.clear()
                    else:
                        break

        if len(slots) < num_bundles:
            raise RuntimeError(
                f"unable to place all {num_bundles} bundles for placement group {pg_id} "
                f"(strategy={norm_strategy}, placed={len(slots)})"
            )

        return PlacementGroupPlan(pg_id=str(pg_id).strip(), strategy=norm_strategy, slots=slots)