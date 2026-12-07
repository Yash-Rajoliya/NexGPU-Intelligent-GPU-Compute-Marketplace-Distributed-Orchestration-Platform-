from dataclasses import dataclass


@dataclass
class GPUHealth:
    gpu_id: str
    healthy: bool = True
    consecutive_failures: int = 0


def record_probe(result: GPUHealth, success: bool, failure_threshold: int = 3) -> GPUHealth:
    if failure_threshold <= 0:
        raise ValueError("failure_threshold must be positive")

    if success:
        result.consecutive_failures = 0
        result.healthy = True
    else:
        result.consecutive_failures += 1
        if result.consecutive_failures >= failure_threshold:
            result.healthy = False
    return result


def test_gpu_becomes_unhealthy_after_threshold():
    gpu = GPUHealth("g1")

    record_probe(gpu, False)
    record_probe(gpu, False)
    record_probe(gpu, False)

    assert gpu.healthy is False


def test_successful_probe_resets_failure_count():
    gpu = GPUHealth("g1", healthy=False, consecutive_failures=3)
    record_probe(gpu, True)

    assert gpu.healthy is True
    assert gpu.consecutive_failures == 0


def test_threshold_must_be_positive():
    import pytest

    with pytest.raises(ValueError):
        record_probe(GPUHealth("g1"), False, failure_threshold=0)