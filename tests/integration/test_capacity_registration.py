import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_CAPACITY_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_CAPACITY_URL")
def test_provider_capacity_registration_and_readback():
    token = os.environ["DGCM_TEST_PROVIDER_TOKEN"]
    provider_id = os.environ["DGCM_TEST_PROVIDER_ID"]
    cluster_name = "pytest-capacity-cluster"

    payload = {
        "providerId": provider_id,
        "clusterName": cluster_name,
        "region": "test-region",
        "nodes": [
            {
                "nodeId": "pytest-node-1",
                "gpus": [
                    {"gpuId": "pytest-gpu-1", "type": "A100-80GB", "memoryGiB": 80}
                ],
            }
        ],
    }

    request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/capacity/registrations",
        data=json.dumps(payload).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        assert response.status in (200, 201, 202)

    read = urllib.request.Request(
        BASE_URL.rstrip() + "/api/v1/capacity/providers/" + provider_id,
        headers={"Authorization": f"Bearer {token}"},
    )
    with urllib.request.urlopen(read, timeout=15) as response:
        result = json.loads(response.read())

    assert result["providerId"] == provider_id
    assert any(c.get("name") == cluster_name for c in result.get("clusters", []))