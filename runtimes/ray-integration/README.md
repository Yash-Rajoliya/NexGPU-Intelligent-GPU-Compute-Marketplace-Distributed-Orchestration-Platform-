# DGCM Ray GPU Cluster & Distributed Job Runtime

Integration runtime (`dgcm_ray` and `operators`) for managing Ray GPU clusters, VRAM/GPU resource allocations, placement groups, step checkpointing, failure recovery policies, and distributed Ray job execution.

## Structure

- **Core Ray Runtime (`python/dgcm_ray/`)**: `cluster_manager.py`, `resource_manager.py`, `placement_group.py`, `checkpoint_hook.py`, `failure_handler.py`, and `job_launcher.py`.
- **Operators (`python/operators/`)**: `ray_cluster.py` (`RayClusterOperator`) and `ray_job.py` (`RayJobOperator`).
- **Configs & Tests (`configs/`, `python/tests/`)**: `ray-cluster.yaml`, `ray-job-template.yaml`, and unit/integration tests.

## Running Tests

```bash
cd runtimes/ray-integration
PYTHONPATH=python pytest -q