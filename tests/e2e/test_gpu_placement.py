"""End-to-end test: verify a workload is placed in an eligible region."""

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
def test_gpu_workload_placement_obeys_region_constraint():
    required_region = os.getenv("DGCM_E2E_REGION", "test-region")

    created = api(
        "POST",
        "/api/v1/workloads",
        {
            "name": f"e2e-placement-{int(time.time())}",
            "image": os.getenv("DGCM_E2E_TEST_IMAGE", "busybox:1.36"),
            "command": ["sh", "-c", "sleep 5"],
            "gpuCount": 1,
            "constraints": {
                "allowedRegions": [required_region],
                "requiredGpuType": os.getenv(
                    "DGCM_E2E_GPU_TYPE", "A100-80GB"
                ),
            },
        },
    )
    workload_id = created.get("id")
    assert workload_id, f"Missing workload ID: {created}"

    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        detail = api("GET", f"/api/v1/workloads/{workload_id}")
        state = str(detail.get("status", "")).upper()

        placement = detail.get("placement") or detail.get("allocation")
        if placement:
            actual_region = placement.get("region")
            assert actual_region == required_region, (
                f"Expected {required_region}, got {placement}"
            )
            return

        if state in {"FAILED", "CANCELLED"}:
            pytest.fail(f"Workload ended before placement: {detail}")

        time.sleep(2)

    pytest.fail(f"No GPU placement observed for {workload_id}")