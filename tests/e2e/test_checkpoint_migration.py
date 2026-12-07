"""End-to-end test: create a checkpoint and request cross-region migration."""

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
    with urllib.request.urlopen(request, timeout=30) as response:
        raw = response.read()
        return json.loads(raw) if raw else {}


@pytest.mark.skipif(
    not BASE_URL or not TOKEN,
    reason="Set DGCM_GATEWAY_URL and DGCM_TEST_TOKEN",
)
def test_checkpoint_can_be_migrated_between_regions():
    if os.getenv("DGCM_E2E_MIGRATION_ENABLED") != "true":
        pytest.skip("Enable migration only in a dedicated multi-region test cluster")

    source_region = os.getenv("DGCM_E2E_SOURCE_REGION", "test-region-a")
    target_region = os.getenv("DGCM_E2E_TARGET_REGION", "test-region-b")

    if source_region == target_region:
        pytest.fail("Source and target regions must be different")

    workload = api(
        "POST",
        "/api/v1/workloads",
        {
            "name": f"e2e-migration-{int(time.time())}",
            "image": os.getenv("DGCM_E2E_TEST_IMAGE", "busybox:1.36"),
            "command": ["sh", "-c", "sleep 300"],
            "gpuCount": 1,
            "constraints": {"allowedRegions": [source_region]},
            "checkpointEnabled": True,
        },
    )
    workload_id = workload.get("id")
    assert workload_id, f"Missing workload ID: {workload}"

    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        detail = api("GET", f"/api/v1/workloads/{workload_id}")
        if str(detail.get("status", "")).upper() == "RUNNING":
            break
        time.sleep(2)
    else:
        pytest.fail("Workload did not start in source region")

    checkpoint = api(
        "POST",
        f"/api/v1/workloads/{workload_id}/checkpoints",
        {"reason": "e2e-cross-region-migration"},
    )
    checkpoint_id = checkpoint.get("id")
    assert checkpoint_id, f"Missing checkpoint ID: {checkpoint}"

    migration = api(
        "POST",
        f"/api/v1/workloads/{workload_id}/migrations",
        {
            "checkpointId": checkpoint_id,
            "targetRegion": target_region,
        },
    )
    assert migration.get("id") or migration.get("status"), migration
    migration_id = migration.get("id")

    deadline = time.monotonic() + 240
    while time.monotonic() < deadline:
        if migration_id:
            state = api("GET", f"/api/v1/migrations/{migration_id}")
        else:
            state = api("GET", f"/api/v1/workloads/{workload_id}")

        status = str(state.get("status", "")).upper()
        if status in {"SUCCEEDED", "COMPLETED", "MIGRATED"}:
            observed_region = (
                state.get("targetRegion")
                or state.get("placement", {}).get("region")
            )
            if observed_region is not None:
                assert observed_region == target_region, state
            return

        if status in {"FAILED", "CANCELLED"}:
            pytest.fail(f"Migration failed: {state}")

        time.sleep(3)

    pytest.fail(f"Migration to {target_region} did not complete")