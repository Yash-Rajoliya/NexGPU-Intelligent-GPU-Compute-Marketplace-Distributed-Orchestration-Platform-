"""Export simulation results as JSON and CSV."""

from __future__ import annotations

import csv
import json
from pathlib import Path
from typing import Any


class SimulationExporter:
    def export_json(
        self,
        result: dict[str, Any],
        output_path: str | Path,
    ) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(
            json.dumps(result, indent=2, sort_keys=True, default=str) + "\n",
            encoding="utf-8",
        )
        return path

    def export_events_csv(
        self,
        result: dict[str, Any],
        output_path: str | Path,
    ) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        events = result.get("metrics", {}).get("events", [])
        fields = sorted({key for event in events for key in event})

        with path.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=fields or ["at", "kind"])
            writer.writeheader()
            writer.writerows(events)

        return path

    def export_placements_csv(
        self,
        result: dict[str, Any],
        output_path: str | Path,
    ) -> Path:
        path = Path(output_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        placements = result.get("metrics", {}).get("placements", [])
        fields = [
            "workload_id",
            "provider_id",
            "region",
            "gpu_ids",
            "hourly_cost",
        ]

        with path.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=fields)
            writer.writeheader()
            for placement in placements:
                row = dict(placement)
                row["gpu_ids"] = ";".join(row.get("gpu_ids", []))
                writer.writerow(row)

        return path