import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_GATEWAY_URL")
def test_workload_can_request_secondary_region():
    token = os.environ["DGCM_TEST_TOKEN"]
    primary = os.environ.get("DGCM_PRIMARY_REGION", "test-region-a")
    secondary = os.environ.get("DGCM_SECONDARY_REGION", "test-region-b")

    payload = {
        "name": "multi-region-failover-test",
        "image": "busybox:1.36",
        "command": ["sh", "-c", "echo failover-test"],
        "gpuCount": 1,
        "constraints": {
            "preferredRegion": primary,
            "allowedRegions": [primary, secondary],
            "allowCrossRegionFailover": True,
        },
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
        result = json.loads(response.read())

    assert result.get("id")
    assert result.get("status", "").upper() in {
        "SUBMITTED", "QUEUED", "SCHEDULED", "RUNNING"
    }