"""Generate providers, clusters, and their GPU inventory."""

from __future__ import annotations

import random

from simulator.generators.cluster_generator import ClusterGenerator
from simulator.generators.gpu_generator import GPUGenerator
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU
from simulator.models.provider import Provider, ProviderStatus


class ProviderGenerator:
    def __init__(
        self,
        *,
        seed: int = 44,
        gpu_generator: GPUGenerator | None = None,
        cluster_generator: ClusterGenerator | None = None,
    ) -> None:
        self.random = random.Random(seed)
        self.gpu_generator = gpu_generator or GPUGenerator(seed=seed + 1)
        self.cluster_generator = cluster_generator or ClusterGenerator(
            seed=seed + 2,
            gpu_generator=self.gpu_generator,
        )

    def generate(
        self,
        count: int,
        *,
        gpus_per_provider: int = 8,
        clusters_per_provider: int = 1,
        regions: tuple[str, ...] = ("ap-south-1", "us-east-1", "eu-west-1"),
    ) -> tuple[list[Provider], list[Cluster]]:
        providers, clusters, _ = self.generate_with_inventory(
            count,
            gpus_per_provider=gpus_per_provider,
            clusters_per_provider=clusters_per_provider,
            regions=regions,
        )
        return providers, clusters

    def generate_with_inventory(
        self,
        count: int,
        *,
        gpus_per_provider: int = 8,
        clusters_per_provider: int = 1,
        regions: tuple[str, ...] = ("ap-south-1", "us-east-1", "eu-west-1"),
    ) -> tuple[list[Provider], list[Cluster], list[GPU]]:
        if count < 1:
            raise ValueError("provider count must be positive")
        if gpus_per_provider < 1:
            raise ValueError("gpus_per_provider must be positive")
        if clusters_per_provider < 1:
            raise ValueError("clusters_per_provider must be positive")
        if not regions:
            raise ValueError("at least one region is required")

        providers: list[Provider] = []
        clusters: list[Cluster] = []
        gpus: list[GPU] = []

        for index in range(count):
            provider_id = f"provider-{index + 1:03d}"
            primary_region = self.random.choice(regions)
            total_gpus = max(
                clusters_per_provider,
                gpus_per_provider + self.random.randint(-2, 2),
            )
            per_cluster = max(1, total_gpus // clusters_per_provider)

            provider_clusters, provider_gpus = self.cluster_generator.generate_for_provider(
                provider_id=provider_id,
                cluster_count=clusters_per_provider,
                gpus_per_cluster=per_cluster,
                regions=regions,
            )

            providers.append(
                Provider(
                    id=provider_id,
                    name=f"GPU Provider {index + 1:03d}",
                    region=primary_region,
                    status=ProviderStatus.ACTIVE,
                    reliability=round(self.random.uniform(0.94, 0.999), 4),
                    clusters=[c.id for c in provider_clusters],
                )
            )
            clusters.extend(provider_clusters)
            gpus.extend(provider_gpus)

        return providers, clusters, gpus