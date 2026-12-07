import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_CAPACITY_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_CAPACITY_URL")
def test_capacity_inventory_contract():
    token = os.environ["DGCM_TEST_TOKEN"]
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/capacity",
        headers={"Authorization": f"Bearer {token}"},
    )

    with urllib.request.urlopen(request, timeout=15) as response:
        body = json.loads(response.read())

    inventory = body if isinstance(body, list) else body.get("items")
    assert isinstance(inventory, list)

    if inventory:
        item = inventory[0]
        assert item.get("providerId")
        assert isinstance(item.get("availableGpuCount"), int)
        assert item["availableGpuCount"] >= 0