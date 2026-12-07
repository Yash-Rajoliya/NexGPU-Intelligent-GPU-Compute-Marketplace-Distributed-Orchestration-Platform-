from __future__ import annotations

from datetime import datetime, timedelta, timezone

from simulator.engine.simulation import Simulation
from simulator.models.cluster import Cluster
from simulator.models.gpu import GPU, GPUState
from simulator.models.provider import Provider, ProviderStatus
from simulator.models.workload import Workload, WorkloadStatus


def test_provider_failure_preempts_running_workload_and_creates_checkpoint():
    start = datetime(2026, 12, 7, 10, 0, 0, tzinfo=timezone.utc)

    providers = [
        Provider(
            id="prov-a",
            name="Provider A",
            region="ap-south-1",
            status=ProviderStatus.ACTIVE,
            reliability=0.99,
            clusters=["cluster-a"],
        ),
        Provider(
            id="prov-b",
            name="Provider B",
            region="us-east-1",
            status=ProviderStatus.ACTIVE,
            reliability=0.99,
            clusters=["cluster-b"],
        ),
    ]
    clusters = [
        Cluster(
            id="cluster-a",
            provider_id="prov-a",
            region="ap-south-1",
            gpu_ids=["gpu-a-1"],
            healthy=True,
        ),
        Cluster(
            id="cluster-b",
            provider_id="prov-b",
            region="us-east-1",
            gpu_ids=["gpu-b-1"],
            healthy=True,
        ),
    ]
    gpus = [
        GPU(
            id="gpu-a-1",
            provider_id="prov-a",
            cluster_id="cluster-a",
            model="H100",
            memory_gib=80,
            performance_units=450,
            hourly_cost=4.50,
            region="ap-south-1",
            state=GPUState.AVAILABLE,
        ),
        GPU(
            id="gpu-b-1",
            provider_id="prov-b",
            cluster_id="cluster-b",
            model="H100",
            memory_gib=80,
            performance_units=450,
            hourly_cost=4.50,
            region="us-east-1",
            state=GPUState.AVAILABLE,
        ),
    ]
    workloads = [
        Workload(
            id="wl-preempt-1",
            tenant_id="tenant-01",
            name="long-training-job",
            gpu_count=1,
            gpu_memory_gib=80,
            duration_seconds=1800,
            submitted_at=start,
            deadline=start + timedelta(hours=2),
            priority="high",
            max_hourly_price=10.0,
            checkpointable=True,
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
    sim.schedule_initial_events()
    sim.loop.schedule(
        type(
            "Evt",
            (),
            {
                "at": start + timedelta(seconds=120),
                "kind": "provider_failure",
                "payload": {"provider_id": "prov-a"},
            },
        )()
    )

    result = sim.run(until=start + timedelta(hours=1))
    wl = sim.workloads["wl-preempt-1"]

    assert result["metrics"]["provider_failures"] >= 1
    assert result["metrics"]["checkpoints_created"] >= 1
    assert wl.failure_count >= 1
    assert wl.status == WorkloadStatus.SUCCEEDED