import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_CAPACITY_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_CAPACITY_URL")
def test_provider_agent_heartbeat_updates_health():
    token = os.environ["DGCM_TEST_PROVIDER_TOKEN"]
    provider_id = os.environ["DGCM_TEST_PROVIDER_ID"]

    payload = {
        "providerId": provider_id,
        "agentVersion": "integration-test",
        "status": "HEALTHY",
        "reportedAt": "2026-10-10T00:00:00Z",
        "nodes": [],
    }
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/capacity/heartbeats",
        data=json.dumps(payload).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        assert response.status in (200, 202, 204)