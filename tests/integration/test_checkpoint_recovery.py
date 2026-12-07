import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_CHECKPOINT_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_CHECKPOINT_URL")
def test_checkpoint_can_be_created_and_retrieved():
    token = os.environ["DGCM_TEST_TOKEN"]
    workload_id = os.environ["DGCM_CHECKPOINT_TEST_WORKLOAD_ID"]

    request = urllib.request.Request(
        BASE_URL.rstrip("/") + f"/api/v1/workloads/{workload_id}/checkpoints",
        data=json.dumps({"reason": "integration-test"}).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        checkpoint = json.loads(response.read())

    assert checkpoint.get("id")
    assert checkpoint.get("status", "CREATED").upper() in {
        "CREATED", "UPLOADED", "AVAILABLE", "COMPLETED"
    }

    read = urllib.request.Request(
        BASE_URL.rstrip("/") + f"/api/v1/checkpoints/{checkpoint['id']}",
        headers={"Authorization": f"Bearer {token}"},
    )
    with urllib.request.urlopen(read, timeout=15) as response:
        detail = json.loads(response.read())

    assert detail["id"] == checkpoint["id"]