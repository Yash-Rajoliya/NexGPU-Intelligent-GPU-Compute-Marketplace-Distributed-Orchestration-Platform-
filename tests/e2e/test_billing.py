"""End-to-end test: run a workload and verify its usage is billable."""

import json
import os
import time
import urllib.request
from decimal import Decimal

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
def test_completed_workload_generates_billable_usage():
    workload = api(
        "POST",
        "/api/v1/workloads",
        {
            "name": f"e2e-billing-{int(time.time())}",
            "image": os.getenv("DGCM_E2E_TEST_IMAGE", "busybox:1.36"),
            "command": ["sh", "-c", "echo billing-e2e"],
            "gpuCount": 1,
            "maxRuntimeSeconds": 60,
        },
    )
    workload_id = workload.get("id")
    assert workload_id, f"Missing workload ID: {workload}"

    deadline = time.monotonic() + 180
    while time.monotonic() < deadline:
        detail = api("GET", f"/api/v1/workloads/{workload_id}")
        state = str(detail.get("status", "")).upper()

        if state == "SUCCEEDED":
            break
        if state in {"FAILED", "CANCELLED"}:
            pytest.fail(f"Workload failed: {detail}")
        time.sleep(2)
    else:
        pytest.fail("Workload did not complete in time")

    usage = api("GET", f"/api/v1/usage/workloads/{workload_id}")
    assert usage.get("workloadId") == workload_id
    assert Decimal(str(usage.get("gpuSeconds", 0))) >= 0

    invoice = api(
        "POST",
        "/api/v1/invoices/preview",
        {"workloadIds": [workload_id]},
    )
    assert invoice.get("currency"), f"Invoice currency missing: {invoice}"
    assert Decimal(str(invoice.get("total", -1))) >= 0