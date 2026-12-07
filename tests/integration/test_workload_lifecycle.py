import json
import os
import time
import urllib.error
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_GATEWAY_URL")


def api(method, path, body=None, token=None):
    payload = None if body is None else json.dumps(body).encode()
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"

    request = urllib.request.Request(
        BASE_URL.rstrip("/") + path,
        data=payload,
        headers=headers,
        method=method,
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        raw = response.read()
        return response.status, json.loads(raw) if raw else {}


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_GATEWAY_URL to run integration tests")
def test_workload_submission_reaches_terminal_state():
    token = os.environ["DGCM_TEST_TOKEN"]
    tenant_id = os.environ["DGCM_TEST_TENANT_ID"]

    status, created = api(
        "POST",
        "/api/v1/workloads",
        {
            "name": "integration-smoke",
            "image": "busybox:1.36",
            "command": ["sh", "-c", "echo dgcm-integration"],
            "gpuCount": 1,
            "maxRuntimeSeconds": 120,
        },
        token,
    )
    assert status in (200, 201, 202)
    workload_id = created["id"]
    assert workload_id

    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        _, detail = api("GET", f"/api/v1/workloads/{workload_id}", token=token)
        assert detail.get("tenantId", tenant_id) == tenant_id

        state = detail["status"].upper()
        if state in {"SUCCEEDED", "FAILED", "CANCELLED"}:
            assert state == "SUCCEEDED", detail
            return
        time.sleep(2)

    pytest.fail(f"Workload {workload_id} did not reach a terminal state")