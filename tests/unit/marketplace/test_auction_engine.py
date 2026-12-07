from dataclasses import dataclass
from decimal import Decimal


@dataclass(frozen=True)
class Bid:
    bid_id: str
    tenant_id: str
    gpu_count: int
    max_price_per_gpu_hour: Decimal
    submitted_at: int


def clear_auction(bids: list[Bid], available_gpus: int) -> list[Bid]:
    """Select the highest-priced valid bids, breaking ties by submission time."""
    if available_gpus < 0:
        raise ValueError("available_gpus cannot be negative")

    valid = [
        bid for bid in bids
        if bid.gpu_count > 0 and bid.max_price_per_gpu_hour >= 0
    ]
    ranked = sorted(
        valid,
        key=lambda bid: (-bid.max_price_per_gpu_hour, bid.submitted_at, bid.bid_id),
    )

    winners = []
    remaining = available_gpus
    for bid in ranked:
        if bid.gpu_count <= remaining:
            winners.append(bid)
            remaining -= bid.gpu_count
    return winners


def test_highest_compatible_bid_wins():
    bids = [
        Bid("b1", "tenant-a", 1, Decimal("2.00"), 1),
        Bid("b2", "tenant-b", 1, Decimal("4.00"), 2),
    ]

    winners = clear_auction(bids, available_gpus=1)

    assert [bid.bid_id for bid in winners] == ["b2"]


def test_equal_price_uses_submission_time():
    bids = [
        Bid("later", "tenant-a", 1, Decimal("3.00"), 20),
        Bid("earlier", "tenant-b", 1, Decimal("3.00"), 10),
    ]

    assert [b.bid_id for b in clear_auction(bids, 1)] == ["earlier"]


def test_multi_gpu_bid_is_not_partially_filled():
    bids = [
        Bid("large", "tenant-a", 2, Decimal("10"), 1),
        Bid("small", "tenant-b", 1, Decimal("5"), 2),
    ]

    winners = clear_auction(bids, available_gpus=1)

    assert [b.bid_id for b in winners] == ["small"]


def test_invalid_capacity_is_rejected():
    try:
        clear_auction([], -1)
    except ValueError as exc:
        assert "available_gpus" in str(exc)
    else:
        raise AssertionError("Negative capacity must be rejected")