from __future__ import annotations

from datetime import datetime, timedelta, timezone

from simulator.engine.simulation import Simulation
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU, GPUState
from simulator.models.provider import Provider, ProviderStatus
from simulator.models.workload import Workload, WorkloadStatus


def test_workload_billing_cost_accumulates_on_completion():
    start = datetime(2026, 12, 7, 8, 0, 0, tzinfo=timezone.utc)
    hourly_rate = 4.00
    duration_sec = 1800  # 0.5 hours -> expected cost = 2.00

    providers = [
        Provider(
            id="prov-bill-1",
            name="Billing Provider 1",
            region="us-east-1",
            status=ProviderStatus.ACTIVE,
            reliability=0.999,
            clusters=["cluster-bill-1"],
        )
    ]
    clusters = [
        Cluster(
            id="cluster-bill-1",
            provider_id="prov-bill-1",
            region="us-east-1",
            gpu_ids=["gpu-bill-1"],
            healthy=True,
        )
    ]
    gpus = [
        GPU(
            id="gpu-bill-1",
            provider_id="prov-bill-1",
            cluster_id="cluster-bill-1",
            model="H100",
            memory_gib=80,
            performance_units=450,
            hourly_cost=hourly_rate,
            region="us-east-1",
            state=GPUState.AVAILABLE,
        )
    ]
    workloads = [
        Workload(
            id="wl-bill-1",
            tenant_id="tenant-bill",
            name="half-hour-job",
            gpu_count=1,
            gpu_memory_gib=80,
            duration_seconds=duration_sec,
            submitted_at=start,
            deadline=start + timedelta(hours=1),
            priority="normal",
            max_hourly_price=10.0,
            checkpointable=False,
            status=WorkloadStatus.QUEUED,
        )
    ]

    sim = Simulation(
        start_time=start,
        providers=providers,
        clusters=clusters,
        gpus=gpus,
        workloads=workloads,
    )
    result = sim.run(until=start + timedelta(hours=1))

    completed_wl = sim.workloads["wl-bill-1"]
    assert completed_wl.status == WorkloadStatus.SUCCEEDED
    assert completed_wl.total_cost == 2.0
    assert result["metrics"]["completed"] == 1
    assert result["metrics"]["total_cost"] == 2.0