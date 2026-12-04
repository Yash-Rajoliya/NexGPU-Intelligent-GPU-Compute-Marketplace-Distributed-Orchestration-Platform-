from __future__ import annotations

from typing import Any

from dgcm_prediction.inference.predictor import WorkloadPredictor, predictor


class BatchPredictor:
    def __init__(self, single_predictor: WorkloadPredictor = predictor) -> None:
        self.single_predictor = single_predictor

    def predict_batch(
        self,
        items: list[dict[str, Any]] | None,
        confidence_level: float | None = None,
    ) -> list[dict[str, Any]]:
        if not isinstance(items, list) or len(items) == 0:
            return []

        results: list[dict[str, Any]] = []
        for idx, item in enumerate(items):
            safe_item = (
                item if isinstance(item, dict) else {"workload_id": f"batch-item-{idx}"}
            )
            res = self.single_predictor.predict(
                safe_item, confidence_level=confidence_level
            )
            results.append(
                {
                    "workload_id": res.workload_id,
                    "gpu_model": res.gpu_model,
                    "memory": res.memory,
                    "duration": res.duration,
                    "failure": res.failure,
                    "confidence_intervals": res.confidence_intervals,
                    "fallback_used": res.fallback_used,
                }
            )
        return results


batch_predictor = BatchPredictor()