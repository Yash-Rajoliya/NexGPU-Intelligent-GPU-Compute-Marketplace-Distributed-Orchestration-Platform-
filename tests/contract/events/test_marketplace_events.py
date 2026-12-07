from decimal import Decimal


def validate_marketplace_event(event: dict) -> None:
    for field in ("eventId", "eventType", "occurredAt", "payload"):
        assert field in event
    assert event["eventType"].startswith("market.")
    assert isinstance(event["payload"], dict)

    if "pricePerGpuHour" in event["payload"]:
        assert Decimal(str(event["payload"]["pricePerGpuHour"])) >= 0


def test_offer_created_event_contract():
    event = {
        "eventId": "evt-market-1",
        "eventType": "market.offer.created",
        "occurredAt": "2026-10-10T10:00:00Z",
        "payload": {
            "offerId": "offer-1",
            "gpuType": "H100",
            "pricePerGpuHour": "3.25",
        },
    }

    validate_marketplace_event(event)


def test_negative_offer_price_is_rejected():
    import pytest

    event = {
        "eventId": "evt-market-2",
        "eventType": "market.offer.created",
        "occurredAt": "2026-10-10T10:00:00Z",
        "payload": {"pricePerGpuHour": "-1"},
    }

    with pytest.raises(AssertionError):
        validate_marketplace_event(event)