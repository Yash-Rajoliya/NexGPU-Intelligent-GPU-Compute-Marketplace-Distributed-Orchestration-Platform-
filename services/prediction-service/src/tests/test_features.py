from dgcm_prediction.features.gpu_features import extract_gpu_features
from dgcm_prediction.features.historical_features import extract_historical_features
from dgcm_prediction.features.workload_features import extract_workload_features


def test_extracts_workload_gpu_and_historical_features():
    payload = {
        "workload_id": "wl-101",
        "workload_type": "TRAINING",
        "model_params_billions": 13.0,
        "batch_size": 8,
        "sequence_length": 2048,
        "gpu_count": 4,
        "precision": "BF16",
        "distributed_strategy": "FSDP",
        "max_steps": 500,
        "gpu_model": "H100-SXM5",
        "temperature_celsius": 72.0,
        "ecc_errors": 1,
        "health_score": 92.0,
        "historical_runs": [
            {"duration_seconds": 1200, "peak_memory_mb": 42000, "step_time_ms": 2400, "status": "COMPLETED"},
            {"duration_seconds": 1500, "peak_memory_mb": 45000, "step_time_ms": 2600, "status": "FAILED"},
        ],
    }

    wf = extract_workload_features(payload)
    gf = extract_gpu_features(payload)
    hf = extract_historical_features(payload)

    assert wf.workload_id == "wl-101"
    assert wf.parameter_memory_mb > 0
    assert wf.optimizer_memory_mb > 0
    assert gf.gpu_model == "H100-SXM5"
    assert gf.vram_mb == 81920.0
    assert hf.sample_count == 2
    assert hf.historical_failure_rate == 0.5