"""Export utilities for simulation results, metrics, and event traces."""

from __future__ import annotations

import csv
import json
from pathlib import Path
from typing import Any


class SimulationExporter:
    """Exports normalized simulation outputs to JSON, summary JSON, and CSV."""

    def normalize_result(self, result: dict[str, Any]) -> dict[str, Any]:
        metrics = dict(result.get("metrics") or {})
        events = list(metrics.get("events") or [])
        placements = list(metrics.get("placements") or [])
        workload_statuses = dict(result.get("workload_statuses") or {})
        capacity = dict(result.get("capacity") or {})

        return {
            "scenario": result.get("scenario", "custom"),
            "start_time": result.get("start_time"),
            "end_time": result.get("end_time"),
            "pending_events": int(result.get("pending_events", 0)),
            "workload_statuses": workload_statuses,
            "capacity": capacity,
            "metrics": {
                "submitted": int(metrics.get("submitted", 0)),
                "started": int(metrics.get("started", 0)),
                "completed": int(metrics.get("completed", 0)),
                "failed": int(metrics.get("failed", 0)),
                "preempted": int(metrics.get("preempted", 0)),
                "provider_failures": int(metrics.get("provider_failures", 0)),
                "checkpoints_created": int(metrics.get("checkpoints_created", 0)),
                "total_cost": round(float(metrics.get("total_cost", 0.0)), 6),
                "completion_rate": round(float(metrics.get("completion_rate", 0.0)), 4),
                "average_queue_wait_seconds": round(
                    float(metrics.get("average_queue_wait_seconds", 0.0)), 4
                ),
                "max_queue_wait_seconds": round(
                    float(metrics.get("max_queue_wait_seconds", 0.0)), 4
                ),
                "placement_count": len(placements),
                "event_count": len(events),
                "placements": placements,
                "events": events,
            },
        }

    def to_json(self, result: dict[str, Any], output_path: str | Path) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        normalized = self.normalize_result(result)
        path.write_text(json.dumps(normalized, indent=2, sort_keys=True), encoding="utf-8")
        return path

    def summary_to_json(self, result: dict[str, Any], output_path: str | Path) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        normalized = self.normalize_result(result)
        summary = {
            "scenario": normalized["scenario"],
            "start_time": normalized["start_time"],
            "end_time": normalized["end_time"],
            "pending_events": normalized["pending_events"],
            "workload_statuses": normalized["workload_statuses"],
            "metrics": {
                k: v
                for k, v in normalized["metrics"].items()
                if k not in {"placements", "events"}
            },
        }
        path.write_text(json.dumps(summary, indent=2, sort_keys=True), encoding="utf-8")
        return path

    def events_to_csv(self, result: dict[str, Any], output_path: str | Path) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        normalized = self.normalize_result(result)
        events = normalized["metrics"]["events"]

        fieldnames = ["seq", "at", "kind", "details_json"]
        with path.open("w", newline="", encoding="utf-8") as fh:
            writer = csv.DictWriter(fh, fieldnames=fieldnames)
            writer.writeheader()
            for idx, ev in enumerate(events, start=1):
                extra = {
                    k: v
                    for k, v in ev.items()
                    if k not in {"seq", "at", "kind"}
                }
                writer.writerow({
                    "seq": ev.get("seq", idx),
                    "at": ev.get("at", ""),
                    "kind": ev.get("kind", ""),
                    "details_json": json.dumps(extra, sort_keys=True),
                })
        return path