from __future__ import annotations

import pytest

from simulator.generators.checkpoint_generator import CheckpointGenerator


def test_checkpoint_generation_determinism_and_fields():
    gen_a = CheckpointGenerator(seed=77)
    gen_b = CheckpointGenerator(seed=77)

    ckpt_a = gen_a.generate(
        workload_id="wl-ckpt-1",
        gpu_count=4,
        elapsed_runtime_seconds=900,
        sequence=2,
    )
    ckpt_b = gen_b.generate(
        workload_id="wl-ckpt-1",
        gpu_count=4,
        elapsed_runtime_seconds=900,
        sequence=2,
    )

    assert ckpt_a.id == "wl-ckpt-1-checkpoint-0002"
    assert ckpt_a.workload_id == "wl-ckpt-1"
    assert ckpt_a.sequence == 2
    assert ckpt_a.runtime_seconds == 900
    assert ckpt_a.valid is True
    assert ckpt_a.size_gib > 0
    assert ckpt_a.restore_seconds >= 0
    assert ckpt_a.size_gib == ckpt_b.size_gib
    assert ckpt_a.restore_seconds == ckpt_b.restore_seconds


@pytest.mark.parametrize(
    ("gpu_count", "elapsed", "sequence"),
    [
        (0, 100, 1),
        (2, -1, 1),
        (2, 100, 0),
    ],
)
def test_checkpoint_generator_rejects_invalid_inputs(gpu_count: int, elapsed: int, sequence: int):
    gen = CheckpointGenerator(seed=77)
    with pytest.raises(ValueError):
        gen.generate(
            workload_id="wl-invalid",
            gpu_count=gpu_count,
            elapsed_runtime_seconds=elapsed,
            sequence=sequence,
        )