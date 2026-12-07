def validate_checkpoint_event(event: dict) -> None:
    for field in ("eventId", "eventType", "occurredAt", "payload"):
        assert field in event
    assert event["eventType"].startswith("checkpoint.")

    payload = event["payload"]
    if event["eventType"] == "checkpoint.created":
        assert payload.get("checkpointId")
        assert payload.get("workloadId")


def test_checkpoint_created_event_contract():
    validate_checkpoint_event({
        "eventId": "evt-cp-1",
        "eventType": "checkpoint.created",
        "occurredAt": "2026-10-10T10:00:00Z",
        "payload": {
            "checkpointId": "cp-1",
            "workloadId": "workload-1",
            "sizeBytes": 4096,
        },
    })


def test_checkpoint_created_requires_identifiers():
    import pytest

    with pytest.raises(AssertionError):
        validate_checkpoint_event({
            "eventId": "evt-cp-2",
            "eventType": "checkpoint.created",
            "occurredAt": "2026-10-10T10:00:00Z",
            "payload": {},
        })