from decimal import Decimal


def calculate_usage_cost(
    gpu_count: int,
    runtime_seconds: int,
    hourly_price: Decimal,
) -> Decimal:
    if gpu_count <= 0:
        raise ValueError("gpu_count must be positive")
    if runtime_seconds < 0:
        raise ValueError("runtime_seconds cannot be negative")
    if hourly_price < 0:
        raise ValueError("hourly_price cannot be negative")

    cost = (
        Decimal(gpu_count)
        * Decimal(runtime_seconds)
        * hourly_price
        / Decimal(3600)
    )
    return cost.quantize(Decimal("0.0001"))


def test_usage_cost_uses_gpu_seconds():
    assert calculate_usage_cost(2, 3600, Decimal("1.50")) == Decimal("3.0000")


def test_partial_hour_is_prorated():
    assert calculate_usage_cost(1, 1800, Decimal("2.00")) == Decimal("1.0000")


def test_zero_runtime_costs_zero():
    assert calculate_usage_cost(4, 0, Decimal("3.00")) == Decimal("0.0000")


def test_negative_runtime_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        calculate_usage_cost(1, -1, Decimal("1.00"))