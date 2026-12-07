from datetime import datetime, timezone


def validate_workload_event(event: dict) -> None:
    for field in ("eventId", "eventType", "occurredAt", "tenantId", "workloadId", "payload"):
        assert field in event, f"Missing field: {field}"

    assert event["eventType"].startswith("workload.")
    assert event["tenantId"]
    assert event["workloadId"]
    datetime.fromisoformat(event["occurredAt"].replace("Z", "+00:00"))
    assert isinstance(event["payload"], dict)


def test_workload_submitted_event_contract():
    event = {
        "eventId": "evt-1",
        "eventType": "workload.submitted",
        "occurredAt": "2026-10-10T10:00:00Z",
        "tenantId": "tenant-a",
        "workloadId": "workload-1",
        "payload": {"gpuCount": 2, "image": "registry.example/ml:v1"},
    }

    validate_workload_event(event)


def test_invalid_workload_event_is_rejected():
    import pytest

    with pytest.raises(AssertionError):
        validate_workload_event({"eventType": "market.bid.created"})