import json
import os
import urllib.request

import pytest

BASE_URL = os.getenv("DGCM_BILLING_URL")


@pytest.mark.skipif(not BASE_URL, reason="Set DGCM_BILLING_URL")
def test_usage_records_are_visible_to_billing():
    token = os.environ["DGCM_TEST_TOKEN"]
    workload_id = os.environ["DGCM_BILLING_TEST_WORKLOAD_ID"]

    request = urllib.request.Request(
        BASE_URL.rstrip("/") + f"/api/v1/usage/workloads/{workload_id}",
        headers={"Authorization": f"Bearer {token}"},
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        usage = json.loads(response.read())

    assert usage["workloadId"] == workload_id
    assert float(usage.get("gpuSeconds", 0)) >= 0

    invoice_request = urllib.request.Request(
        BASE_URL.rstrip("/") + "/api/v1/invoices/preview",
        data=json.dumps({"workloadIds": [workload_id]}).encode(),
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(invoice_request, timeout=15) as response:
        invoice = json.loads(response.read())

    assert float(invoice.get("total", -1)) >= 0
    assert invoice.get("currency")