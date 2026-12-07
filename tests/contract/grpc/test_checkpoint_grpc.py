import os

import pytest

TARGET = os.getenv("DGCM_CHECKPOINT_GRPC_TARGET")


@pytest.mark.skipif(not TARGET, reason="Set DGCM_CHECKPOINT_GRPC_TARGET")
def test_checkpoint_grpc_channel_is_reachable():
    grpc = pytest.importorskip("grpc")

    with grpc.insecure_channel(TARGET) as channel:
        grpc.channel_ready_future(channel).result(timeout=5)