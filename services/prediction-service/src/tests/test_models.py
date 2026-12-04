from dgcm_prediction.features.gpu_features import extract_gpu_features
from dgcm_prediction.features.historical_features import extract_historical_features
from dgcm_prediction.features.workload_features import extract_workload_features
from dgcm_prediction.models.duration_model import DurationModel
from dgcm_prediction.models.failure_model import FailureModel
from dgcm_prediction.models.gpu_memory_model import GpuMemoryModel


def test_memory_duration_and_failure_models_produce_valid_predictions():
    payload = {
        "workload_id": "wl-202",
        "workload_type": "TRAINING",
        "model_params_billions": 7.0,
        "batch_size": 16,
        "sequence_length": 2048,
        "gpu_count": 2,
        "precision": "BF16",
        "distributed_strategy": "DDP",
        "max_steps": 200,
        "gpu_model": "H100-SXM5",
        "temperature_celsius": 85.0,
        "ecc_errors": 6,
        "health_score": 55.0,
    }

    wf = extract_workload_features(payload)
    gf = extract_gpu_features(payload)
    hf = extract_historical_features(payload)

    mem = GpuMemoryModel(safety_headroom=1.15).predict(wf, gf, hf)
    dur = DurationModel().predict(wf, gf, hf)
    fail = FailureModel().predict(wf, gf, hf, mem)

    assert mem.recommended_memory_mb >= mem.predicted_peak_memory_mb
    assert 0.0 <= mem.oom_risk_score <= 1.0
    assert dur.predicted_duration_seconds > 0
    assert dur.throughput_samples_per_sec > 0
    assert 0.0 <= fail.failure_probability <= 1.0
    assert fail.risk_level in {"LOW", "MEDIUM", "HIGH"}