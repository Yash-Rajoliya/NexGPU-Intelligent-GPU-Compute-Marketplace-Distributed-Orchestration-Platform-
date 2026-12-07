from dataclasses import dataclass


@dataclass
class GPU:
    gpu_id: str
    provider_id: str
    healthy: bool = True
    allocated_to: str | None = None


class CapacityManager:
    def __init__(self, gpus: list[GPU]):
        self.gpus = {gpu.gpu_id: gpu for gpu in gpus}

    def reserve(self, gpu_ids: list[str], workload_id: str) -> None:
        if not gpu_ids or len(set(gpu_ids)) != len(gpu_ids):
            raise ValueError("GPU IDs must be non-empty and unique")

        selected = [self.gpus.get(gpu_id) for gpu_id in gpu_ids]
        if any(gpu is None for gpu in selected):
            raise ValueError("Unknown GPU")
        if any(not gpu.healthy or gpu.allocated_to for gpu in selected):
            raise ValueError("GPU unavailable")

        # Validate all GPUs before changing any of them.
        for gpu in selected:
            gpu.allocated_to = workload_id

    def release(self, gpu_ids: list[str], workload_id: str) -> None:
        for gpu_id in gpu_ids:
            gpu = self.gpus[gpu_id]
            if gpu.allocated_to == workload_id:
                gpu.allocated_to = None


def test_reservation_is_atomic_on_insufficient_capacity():
    manager = CapacityManager([GPU("g1", "p1"), GPU("g2", "p1", healthy=False)])

    try:
        manager.reserve(["g1", "g2"], "w1")
    except ValueError:
        pass
    else:
        raise AssertionError("Unhealthy GPU should prevent reservation")

    assert manager.gpus["g1"].allocated_to is None


def test_reservation_assigns_all_requested_gpus():
    manager = CapacityManager([GPU("g1", "p1"), GPU("g2", "p1")])
    manager.reserve(["g1", "g2"], "w1")

    assert manager.gpus["g1"].allocated_to == "w1"
    assert manager.gpus["g2"].allocated_to == "w1"


def test_release_does_not_release_another_workloads_gpu():
    manager = CapacityManager([GPU("g1", "p1", allocated_to="w2")])
    manager.release(["g1"], "w1")

    assert manager.gpus["g1"].allocated_to == "w2"