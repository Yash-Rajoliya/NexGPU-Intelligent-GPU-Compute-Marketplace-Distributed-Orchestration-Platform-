from dataclasses import dataclass


@dataclass(frozen=True)
class Node:
    node_id: str
    region: str
    zone: str
    available_gpus: int


def select_nodes(
    nodes: list[Node],
    region: str,
    gpu_count: int,
    required_zones: set[str] | None = None,
) -> list[Node]:
    if gpu_count <= 0:
        raise ValueError("gpu_count must be positive")

    eligible = [
        node for node in nodes
        if node.region == region and node.available_gpus > 0
        and (required_zones is None or node.zone in required_zones)
    ]

    selected: list[Node] = []
    remaining = gpu_count
    for node in sorted(eligible, key=lambda n: (n.zone, n.node_id)):
        selected.append(node)
        remaining -= node.available_gpus
        if remaining <= 0:
            return selected

    return []


def test_topology_filters_by_region_and_zone():
    nodes = [
        Node("n1", "ap-south-1", "zone-a", 4),
        Node("n2", "ap-south-1", "zone-b", 4),
        Node("n3", "us-east-1", "zone-a", 8),
    ]

    selected = select_nodes(nodes, "ap-south-1", 4, {"zone-a"})

    assert [n.node_id for n in selected] == ["n1"]


def test_insufficient_capacity_returns_no_placement():
    nodes = [Node("n1", "r1", "z1", 1)]
    assert select_nodes(nodes, "r1", 4) == []


def test_non_positive_request_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        select_nodes([], "r1", 0)