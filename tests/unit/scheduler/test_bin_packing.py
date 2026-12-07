from dataclasses import dataclass


@dataclass(frozen=True)
class Workload:
    workload_id: str
    gpu_count: int


def first_fit(workloads: list[Workload], gpu_capacity: int) -> list[list[Workload]]:
    if gpu_capacity <= 0:
        raise ValueError("gpu_capacity must be positive")

    bins: list[list[Workload]] = []
    used: list[int] = []

    for workload in workloads:
        if workload.gpu_count <= 0 or workload.gpu_count > gpu_capacity:
            raise ValueError(f"Invalid GPU request: {workload.workload_id}")

        for index, capacity_used in enumerate(used):
            if capacity_used + workload.gpu_count <= gpu_capacity:
                bins[index].append(workload)
                used[index] += workload.gpu_count
                break
        else:
            bins.append([workload])
            used.append(workload.gpu_count)

    return bins


def test_first_fit_packs_compatible_workloads():
    bins = first_fit(
        [Workload("a", 2), Workload("b", 1), Workload("c", 2)],
        gpu_capacity=3,
    )

    assert [[w.workload_id for w in b] for b in bins] == [["a", "b"], ["c"]]


def test_workload_larger_than_bin_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        first_fit([Workload("oversized", 5)], gpu_capacity=4)


def test_no_workloads_produces_no_bins():
    assert first_fit([], gpu_capacity=8) == []