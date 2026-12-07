import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_PREDICTION_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_PREDICTION_URL")
def test_capacity_forecast_returns_valid_horizon():
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/predictions/capacity",
        data=json.dumps({
            "region": "test-region",
            "horizonMinutes": 60,
        }).encode(),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        result = json.loads(response.read())

    assert result.get("region") == "test-region"
    assert result.get("horizonMinutes") == 60
    assert isinstance(result.get("predictions"), list)

    for item in result["predictions"]:
        assert float(item["predictedCapacity"]) >= 0