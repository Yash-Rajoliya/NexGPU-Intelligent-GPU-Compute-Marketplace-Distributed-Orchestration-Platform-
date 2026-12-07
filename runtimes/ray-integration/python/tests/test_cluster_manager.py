from dgcm_ray.cluster_manager import RayClusterManager, RayClusterSpec
from dgcm_ray.placement_group import PlacementGroupPlanner
from dgcm_ray.resource_manager import RayResourceManager


def test_cluster_lifecycle_scaling_and_resource_allocation():
    mgr = RayClusterManager(
        RayClusterSpec(
            cluster_id="ray-gpu-01",
            min_workers=2,
            max_workers=4,
            gpus_per_worker=4,
            vram_per_gpu_mb=81920,
        )
    )
    snap = mgr.start_cluster()
    assert snap["status"] == "RUNNING"
    assert snap["total_gpus"] == 8

    scaled = mgr.scale_workers(1)
    assert scaled["worker_count"] == 1
    assert scaled["free_gpus"] == 4

    res_mgr = RayResourceManager(mgr)
    alloc = res_mgr.allocate(job_id="job-1", gpu_count=2, vram_per_gpu_mb=40960)
    assert alloc.active is True
    assert mgr.total_available_gpus() == 2

    planner = PlacementGroupPlanner()
    pg = planner.plan("pg-1", mgr, num_bundles=1, gpus_per_bundle=2, vram_per_gpu_mb=40960)
    assert pg.total_gpus == 2

    assert res_mgr.release(alloc.allocation_id) is True
    assert mgr.total_available_gpus() == 4