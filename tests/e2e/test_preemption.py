"""End-to-end test: verify a lower-priority spot workload can be preempted.

Requires a test environment that explicitly supports preemption. This test
does not simulate preemption merely by cancelling a workload.
"""

import json
import os
import time
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")
TOKEN = os.getenv("DGCM_TEST_TOKEN")


def api(method, path, body=None):
    request = urllib.request.Request(
        BASE_URL.rstrip("/") + path,
        data=None if body is None else json.dumps(body).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Content-Type": "application/json",
        },
        method=method,
    )
    with urllib.request.urlopen(request, timeout=20) as response:
        raw = response.read()
        return json.loads(raw) if raw else {}


@pytest.mark.skipif(
    not BASE_URL or not TOKEN,
    reason="Set DGCM_GATEWAY_URL and DGCM_TEST_TOKEN",
)
def test_lower_priority_spot_workload_is_preempted():
    if os.getenv("DGCM_E2E_PREEMPTION_ENABLED") != "true":
        pytest.skip("Set DGCM_E2E_PREEMPTION_ENABLED=true in a preemption test cluster")

    region = os.getenv("DGCM_E2E_REGION", "test-region")
    common = {
        "image": os.getenv("DGCM_E2E_TEST_IMAGE", "busybox:1.36"),
        "command": ["sh", "-c", "sleep 300"],
        "gpuCount": 1,
        "constraints": {"allowedRegions": [region]},
    }

    low_priority = {
        **common,
        "name": f"e2e-preemptible-{int(time.time())}",
        "priority": "LOW",
        "marketType": "SPOT",
        "preemptible": True,
    }
    low = api("POST", "/api/v1/workloads", low_priority)
    low_id = low.get("id")
    assert low_id, f"Missing preemptible workload ID: {low}"

    # Wait until the first workload is running before submitting the higher
    # priority workload, otherwise this test would not prove preemption.
    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        low_detail = api("GET", f"/api/v1/workloads/{low_id}")
        if str(low_detail.get("status", "")).upper() == "RUNNING":
            break
        if str(low_detail.get("status", "")).upper() in {"FAILED", "CANCELLED"}:
            pytest.fail(f"Preemptible workload failed before preemption: {low_detail}")
        time.sleep(2)
    else:
        pytest.fail("Preemptible workload never reached RUNNING")

    high = api(
        "POST",
        "/api/v1/workloads",
        {
            **common,
            "name": f"e2e-priority-{int(time.time())}",
            "priority": "HIGH",
            "marketType": "ON_DEMAND",
            "preemptible": False,
        },
    )
    assert high.get("id"), f"Missing high-priority workload ID: {high}"

    deadline = time.monotonic() + 180
    while time.monotonic() < deadline:
        low_detail = api("GET", f"/api/v1/workloads/{low_id}")
        state = str(low_detail.get("status", "")).upper()

        if state in {"PREEMPTED", "CHECKPOINTING", "REQUEUED"}:
            return

        time.sleep(2)

    pytest.fail(
        "The lower-priority workload was not observed in a preemption-related state"
    )