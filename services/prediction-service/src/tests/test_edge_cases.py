from fastapi.testclient import TestClient

from dgcm_prediction.features.gpu_features import extract_gpu_features
from dgcm_prediction.features.historical_features import extract_historical_features
from dgcm_prediction.features.workload_features import extract_workload_features
from dgcm_prediction.inference.predictor import WorkloadPredictor
from dgcm_prediction.main import app
from dgcm_prediction.models.model_registry import ModelRegistry

client = TestClient(app)


def test_null_and_malformed_telemetry_inputs_handled_safely():
    payload = {
        "workload_id": "  wl-null-telemetry  ",
        "model_params_billions": None,
        "batch_size": None,
        "sequence_length": None,
        "gpu_count": None,
        "gpu_model": "h100_sxm5",
        "temperature_celsius": None,
        "power_utilization_ratio": None,
        "ecc_errors": None,
        "health_score": None,
        "historical_runs": None,
        "telemetry": {"temperature_celsius": "invalid", "ecc_errors": -2},
    }

    wf = extract_workload_features(payload)
    gf = extract_gpu_features(payload)
    hf = extract_historical_features(payload)

    assert wf.workload_id == "wl-null-telemetry"
    assert wf.batch_size >= 1
    assert wf.sequence_length >= 1
    assert gf.gpu_model == "H100-SXM5"
    assert gf.temperature_celsius == 58.0
    assert gf.ecc_errors == 0
    assert hf.sample_count == 0
    assert hf.historical_failure_rate == 0.05


def test_predictor_falls_back_gracefully_on_model_error_and_validates_request():
    class BrokenMemoryModel:
        def predict(self, *_args, **_kwargs):
            raise RuntimeError("simulated model mismatch")

    registry = ModelRegistry()
    registry.gpu_memory_model = BrokenMemoryModel()  # type: ignore[assignment]
    resilient_predictor = WorkloadPredictor(registry=registry)

    outcome = resilient_predictor.predict({"workload_id": "wl-fallback"})
    assert outcome.fallback_used is True
    assert outcome.memory["recommended_memory_mb"] > 0
    assert outcome.duration["predicted_duration_seconds"] > 0

    blank_id_resp = client.post(
        "/api/v1/predictions/resource",
        json={"workload_id": "   "},
    )
    assert blank_id_resp.status_code == 422