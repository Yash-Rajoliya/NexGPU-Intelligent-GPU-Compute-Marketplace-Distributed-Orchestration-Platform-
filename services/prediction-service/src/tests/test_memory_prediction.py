
import pytest

from models.gpu_memory import GpuMemoryModel
from pipelines.inference_pipeline import run_prediction


def test_gpu_memory_prediction_is_positive():
    model = GpuMemoryModel()

    result = model.predict(
        model_parameters_billions=7,
        bytes_per_parameter=2,
        batch_size=4,
        activation_gib_per_sample=0.5,
    )

    assert result.predicted_gib > 0
    assert result.lower_gib < result.predicted_gib < result.upper_gib


def test_memory_increases_with_batch_size():
    model = GpuMemoryModel()

    small = model.predict(
        model_parameters_billions=7,
        batch_size=1,
    )
    large = model.predict(
        model_parameters_billions=7,
        batch_size=8,
    )

    assert large.predicted_gib > small.predicted_gib


def test_memory_rejects_invalid_inputs():
    model = GpuMemoryModel()

    with pytest.raises(ValueError):
        model.predict(model_parameters_billions=-1)

    with pytest.raises(ValueError):
        model.predict(model_parameters_billions=7, batch_size=0)


def test_gpu_memory_inference_contract():
    result = run_prediction(
        "gpu_memory",
        {
            "model_parameters_billions": 7,
            "bytes_per_parameter": 2,
            "batch_size": 2,
            "memory_gib": 24,
            "utilization": 0.5,
        },
    )

    assert result["prediction_type"] == "gpu_memory"
    assert result["unit"] == "GiB"
    assert result["prediction"] > 0
    assert "memory_gib" in result["features"]
