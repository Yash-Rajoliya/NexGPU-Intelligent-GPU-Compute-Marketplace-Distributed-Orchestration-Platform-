import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_GATEWAY_URL")
def test_schedulable_workload_gets_placement():
    token = os.environ["DGCM_TEST_TOKEN"]
    payload = {
        "name": "scheduler-placement-test",
        "image": "busybox:1.36",
        "command": ["sh", "-c", "sleep 5"],
        "gpuCount": 1,
        "constraints": {"region": "test-region"},
    }
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/workloads",
        data=json.dumps(payload).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        workload = json.loads(response.read())

    assert workload["id"]
    assert workload.get("status", "").upper() in {
        "SUBMITTED", "QUEUED", "SCHEDULED", "RUNNING"
    }

    detail_request = urllib.request.Request(
        BASE_URL.rstrip("/") + f"/api/v1/workloads/{workload['id']}",
        headers={"Authorization": f"Bearer {token}"},
    )
    with urllib.request.urlopen(detail_request, timeout=15) as response:
        detail = json.loads(response.read())

    if detail["status"].upper() in {"SCHEDULED", "RUNNING"}:
        assert detail.get("placement") or detail.get("allocation")