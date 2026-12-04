from __future__ import annotations

from typing import Any

from dgcm_prediction.inference.predictor import WorkloadPredictor, predictor


class BatchPredictor:
    def __init__(self, single_predictor: WorkloadPredictor = predictor) -> None:
        self.single_predictor = single_predictor

    def predict_batch(
        self,
        items: list[dict[str, Any]],
        confidence_level: float | None = None,
    ) -> list[dict[str, Any]]:
        results: list[dict[str, Any]] = []
        for item in items:
            res = self.single_predictor.predict(item, confidence_level=confidence_level)
            results.append(
                {
                    "workload_id": res.workload_id,
                    "gpu_model": res.gpu_model,
                    "memory": res.memory,
                    "duration": res.duration,
                    "failure": res.failure,
                    "confidence_intervals": res.confidence_intervals,
                }
            )
        return results


batch_predictor = BatchPredictor()