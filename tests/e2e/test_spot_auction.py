"""End-to-end test: create a spot offer and submit a compatible bid."""

import json
import os
import time
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")
PROVIDER_TOKEN = os.getenv("DGCM_TEST_PROVIDER_TOKEN")
TENANT_TOKEN = os.getenv("DGCM_TEST_TOKEN")


def post_json(path, payload, token):
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + path,
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
            "Accept": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=20) as response:
        raw = response.read()
        return response.status, json.loads(raw) if raw else {}


@pytest.mark.skipif(
    not all([BASE_URL, PROVIDER_TOKEN, TENANT_TOKEN]),
    reason="Set gateway URL and provider/tenant test tokens",
)
def test_spot_offer_accepts_eligible_bid():
    gpu_type = os.getenv("DGCM_E2E_GPU_TYPE", "A100-80GB")
    region = os.getenv("DGCM_E2E_REGION", "test-region")
    offer_price = os.getenv("DGCM_E2E_SPOT_PRICE", "1.00")
    bid_price = os.getenv("DGCM_E2E_BID_PRICE", "2.00")

    _, offer = post_json(
        "/api/v1/marketplace/offers",
        {
            "name": f"e2e-spot-{int(time.time())}",
            "gpuType": gpu_type,
            "region": region,
            "gpuCount": 1,
            "pricePerGpuHour": offer_price,
            "marketType": "SPOT",
        },
        PROVIDER_TOKEN,
    )
    offer_id = offer.get("id")
    assert offer_id, f"Offer response has no ID: {offer}"

    _, bid = post_json(
        "/api/v1/marketplace/bids",
        {
            "offerId": offer_id,
            "gpuCount": 1,
            "maxPricePerGpuHour": bid_price,
        },
        TENANT_TOKEN,
    )
    assert bid.get("id"), f"Bid response has no ID: {bid}"

    # The bid may be queued until the next auction tick.
    state = str(bid.get("status", "")).upper()
    assert state in {
        "SUBMITTED", "PENDING", "QUEUED", "MATCHED",
        "ACCEPTED", "WON", "OPEN",
    }, f"Unexpected bid status: {bid}"