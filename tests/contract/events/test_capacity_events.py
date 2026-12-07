def validate_capacity_event(event: dict) -> None:
    for field in ("eventId", "eventType", "occurredAt", "payload"):
        assert field in event
    assert event["eventType"].startswith("capacity.")

    payload = event["payload"]
    if "availableGpuCount" in payload:
        assert isinstance(payload["availableGpuCount"], int)
        assert payload["availableGpuCount"] >= 0


def test_capacity_updated_event_contract():
    validate_capacity_event({
        "eventId": "evt-cap-1",
        "eventType": "capacity.updated",
        "occurredAt": "2026-10-10T10:00:00Z",
        "payload": {"providerId": "provider-1", "availableGpuCount": 16},
    })


def test_negative_available_gpu_count_is_rejected():
    import pytest

    with pytest.raises(AssertionError):
        validate_capacity_event({
            "eventId": "evt-cap-2",
            "eventType": "capacity.updated",
            "occurredAt": "2026-10-10T10:00:00Z",
            "payload": {"availableGpuCount": -1},
        })