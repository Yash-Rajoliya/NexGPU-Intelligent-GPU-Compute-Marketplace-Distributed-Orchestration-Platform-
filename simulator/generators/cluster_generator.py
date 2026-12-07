"""Generate synthetic GPU clusters and attach generated GPU inventories."""

from __future__ import annotations

import random

from simulator.generators.gpu_generator import GPUGenerator
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU


class ClusterGenerator:
    """Generate multi-cluster topologies with heterogeneous GPU pools."""

    def __init__(
        self,
        *,
        seed: int = 50,
        gpu_generator: GPUGenerator | None = None,
    ) -> None:
        self.random = random.Random(seed)
        self.gpu_generator = gpu_generator or GPUGenerator(seed=seed + 1)

    def generate_for_provider(
        self,
        *,
        provider_id: str,
        cluster_count: int = 2,
        gpus_per_cluster: int = 8,
        regions: tuple[str, ...] = ("ap-south-1", "us-east-1", "eu-west-1"),
    ) -> tuple[list[Cluster], list[GPU]]:
        if not provider_id:
            raise ValueError("provider_id is required")
        if cluster_count < 1:
            raise ValueError("cluster_count must be positive")
        if gpus_per_cluster < 1:
            raise ValueError("gpus_per_cluster must be positive")
        if not regions:
            raise ValueError("at least one region is required")

        clusters: list[Cluster] = []
        all_gpus: list[GPU] = []

        for idx in range(cluster_count):
            cluster_id = f"{provider_id}-cluster-{idx + 1:02d}"
            region = self.random.choice(regions)
            gpus = self.gpu_generator.generate(
                gpus_per_cluster,
                provider_id=provider_id,
                cluster_id=cluster_id,
                region=region,
            )
            all_gpus.extend(gpus)
            clusters.append(
                Cluster(
                    id=cluster_id,
                    provider_id=provider_id,
                    region=region,
                    gpu_ids=[g.id for g in gpus],
                    healthy=True,
                )
            )

        return clusters, all_gpus