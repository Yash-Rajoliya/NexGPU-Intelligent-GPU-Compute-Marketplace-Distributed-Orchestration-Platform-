"""End-to-end test: submit a workload and wait for successful completion."""

import json
import os
import time
import urllib.error
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")
TOKEN = os.getenv("DGCM_TEST_TOKEN")
POLL_INTERVAL_SECONDS = 2
TIMEOUT_SECONDS = 180


def request_json(method, path, body=None):
    if not BASE_URL:
        raise RuntimeError("DGCM_GATEWAY_URL is required")

    headers = {"Accept": "application/json"}
    if body is not None:
        headers["Content-Type"] = "application/json"
    if TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"

    request = urllib.request.Request(
        BASE_URL.rstrip("/") + path,
        data=None if body is None else json.dumps(body).encode("utf-8"),
        headers=headers,
        method=method,
    )

    with urllib.request.urlopen(request, timeout=20) as response:
        raw = response.read()
        return response.status, json.loads(raw) if raw else {}


@pytest.mark.skipif(
    not BASE_URL or not TOKEN,
    reason="Set DGCM_GATEWAY_URL and DGCM_TEST_TOKEN",
)
def test_submit_workload_and_wait_for_success():
    workload_payload = {
        "name": f"e2e-submit-{int(time.time())}",
        "image": os.getenv("DGCM_E2E_TEST_IMAGE", "busybox:1.36"),
        "command": ["sh", "-c", "echo dgcm-e2e-success"],
        "gpuCount": int(os.getenv("DGCM_E2E_GPU_COUNT", "1")),
        "maxRuntimeSeconds": 120,
    }

    status, created = request_json(
        "POST", "/api/v1/workloads", workload_payload
    )
    assert status in (200, 201, 202)
    workload_id = created.get("id")
    assert workload_id, f"Missing workload ID: {created}"

    deadline = time.monotonic() + TIMEOUT_SECONDS

    while time.monotonic() < deadline:
        _, workload = request_json(
            "GET", f"/api/v1/workloads/{workload_id}"
        )
        state = str(workload.get("status", "")).upper()

        if state == "SUCCEEDED":
            return

        if state in {"FAILED", "CANCELLED"}:
            pytest.fail(f"Workload ended in {state}: {workload}")

        time.sleep(POLL_INTERVAL_SECONDS)

    pytest.fail(f"Workload {workload_id} did not finish within the timeout")