import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")


def request_json(method, path, body, token):
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + path,
        data=json.dumps(body).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method=method,
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        return response.status, json.loads(response.read() or b"{}")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_GATEWAY_URL")
def test_marketplace_listing_and_bid_flow():
    token = os.environ["DGCM_TEST_PROVIDER_TOKEN"]
    tenant_token = os.environ["DGCM_TEST_TOKEN"]

    status, listing = request_json(
        "POST",
        "/api/v1/marketplace/offers",
        {
            "gpuType": "A100-80GB",
            "region": "test-region",
            "gpuCount": 2,
            "pricePerGpuHour": "2.50",
        },
        token,
    )
    assert status in (200, 201, 202)
    assert listing.get("id")

    status, bid = request_json(
        "POST",
        "/api/v1/marketplace/bids",
        {
            "offerId": listing["id"],
            "gpuCount": 1,
            "maxPricePerGpuHour": "3.00",
        },
        tenant_token,
    )
    assert status in (200, 201, 202)
    assert bid.get("id")