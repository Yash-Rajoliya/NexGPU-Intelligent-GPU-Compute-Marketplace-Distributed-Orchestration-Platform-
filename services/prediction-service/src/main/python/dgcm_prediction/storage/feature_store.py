
"""Append-only JSON Lines feature storage."""

import json
import math
import threading
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


class FeatureStore:
    def __init__(self, path: Path):
        self.path = path
        self.path.parent.mkdir(parents=True, exist_ok=True)
        self._lock = threading.Lock()

    def append(self, feature_group: str, values: dict[str, Any]) -> None:
        if not feature_group or len(feature_group) > 100:
            raise ValueError("feature_group must contain 1-100 characters")
        if not isinstance(values, dict):
            raise ValueError("values must be an object")

        record = {
            "feature_group": feature_group,
            "recorded_at": datetime.now(timezone.utc).isoformat(),
            "values": values,
        }

        try:
            encoded = json.dumps(
                record,
                separators=(",", ":"),
                allow_nan=False,
            )
        except (TypeError, ValueError) as exc:
            raise ValueError("Feature values must be JSON-serializable and finite") from exc

        with self._lock:
            with self.path.open("a", encoding="utf-8") as stream:
                stream.write(encoded + "\n")
                stream.flush()

    def read(
        self,
        feature_group: str | None = None,
        limit: int = 1000,
    ) -> list[dict[str, Any]]:
        if limit < 1 or limit > 100000:
            raise ValueError("limit must be between 1 and 100000")
        if not self.path.exists():
            return []

        results: list[dict[str, Any]] = []
        with self._lock:
            with self.path.open("r", encoding="utf-8") as stream:
                for line in stream:
                    if not line.strip():
                        continue
                    record = json.loads(line)
                    if feature_group is None or record.get("feature_group") == feature_group:
                        results.append(record)

        return results[-limit:]
