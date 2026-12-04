
import pytest

from models.workload_duration import WorkloadDurationModel
from pipelines.evaluation_pipeline import evaluate_regression
from pipelines.inference_pipeline import run_prediction


def test_duration_prediction_scales_with_work_units():
    model = WorkloadDurationModel()

    small = model.predict(
        estimated_work_units=100,
        gpu_count=2,
        historical_seconds_per_unit=1.5,
    )
    large = model.predict(
        estimated_work_units=200,
        gpu_count=2,
        historical_seconds_per_unit=1.5,
    )

    assert small.predicted_seconds == pytest.approx(75.0)
    assert large.predicted_seconds == pytest.approx(150.0)
    assert small.lower_seconds < small.predicted_seconds < small.upper_seconds


def test_duration_prediction_scales_inversely_with_gpu_count():
    model = WorkloadDurationModel()

    one_gpu = model.predict(estimated_work_units=100, gpu_count=1)
    two_gpus = model.predict(estimated_work_units=100, gpu_count=2)

    assert two_gpus.predicted_seconds == pytest.approx(
        one_gpu.predicted_seconds / 2
    )


def test_duration_rejects_invalid_inputs():
    model = WorkloadDurationModel()

    with pytest.raises(ValueError):
        model.predict(estimated_work_units=-1, gpu_count=1)

    with pytest.raises(ValueError):
        model.predict(estimated_work_units=10, gpu_count=0)


def test_duration_inference_contract():
    result = run_prediction(
        "workload_duration",
        {
            "estimated_work_units": 120,
            "gpu_count": 2,
            "historical_seconds_per_unit": 1.5,
        },
    )

    assert result["prediction_type"] == "workload_duration"
    assert result["prediction"] == pytest.approx(90.0)
    assert result["unit"] == "seconds"
    assert result["interval"]["lower"] < result["prediction"]
    assert result["interval"]["upper"] > result["prediction"]


def test_regression_evaluation_metrics():
    result = evaluate_regression([10, 20, 30], [12, 18, 30])

    assert result["mae"] == pytest.approx(4 / 3)
    assert result["bias"] == pytest.approx(0.0)
    assert result["rmse"] == pytest.approx((8 / 3) ** 0.5)
