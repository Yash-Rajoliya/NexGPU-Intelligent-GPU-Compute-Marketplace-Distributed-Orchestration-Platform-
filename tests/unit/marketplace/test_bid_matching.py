from dataclasses import dataclass
from decimal import Decimal


@dataclass(frozen=True)
class Offer:
    offer_id: str
    region: str
    gpu_type: str
    available_gpus: int
    price_per_gpu_hour: Decimal


@dataclass(frozen=True)
class BidRequest:
    region: str
    gpu_type: str
    gpu_count: int
    max_price_per_gpu_hour: Decimal


def match_bid(request: BidRequest, offers: list[Offer]) -> list[Offer]:
    if request.gpu_count <= 0:
        raise ValueError("gpu_count must be positive")

    eligible = [
        offer for offer in offers
        if offer.region == request.region
        and offer.gpu_type == request.gpu_type
        and offer.available_gpus >= request.gpu_count
        and offer.price_per_gpu_hour <= request.max_price_per_gpu_hour
    ]
    return sorted(eligible, key=lambda o: (o.price_per_gpu_hour, o.offer_id))


def test_matching_respects_region_gpu_type_and_budget():
    offers = [
        Offer("a", "ap-south-1", "H100", 4, Decimal("3.00")),
        Offer("b", "us-east-1", "H100", 4, Decimal("1.00")),
        Offer("c", "ap-south-1", "A100", 4, Decimal("1.00")),
        Offer("d", "ap-south-1", "H100", 4, Decimal("5.00")),
    ]

    result = match_bid(
        BidRequest("ap-south-1", "H100", 2, Decimal("4.00")),
        offers,
    )

    assert [o.offer_id for o in result] == ["a"]


def test_matching_prefers_lowest_price():
    offers = [
        Offer("expensive", "r1", "A100", 8, Decimal("2.50")),
        Offer("cheap", "r1", "A100", 8, Decimal("1.50")),
    ]

    result = match_bid(
        BidRequest("r1", "A100", 1, Decimal("3.00")),
        offers,
    )

    assert result[0].offer_id == "cheap"


def test_invalid_gpu_count_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        match_bid(BidRequest("r1", "A100", 0, Decimal("2")), [])