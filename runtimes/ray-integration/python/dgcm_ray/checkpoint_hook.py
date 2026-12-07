from __future__ import annotations

import hashlib
import json
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path


@dataclass
class CheckpointState:
    checkpoint_id: str
    job_id: str
    step: int
    artifact_path: str
    checksum: str
    saved_at: datetime


class CheckpointHook:
    def __init__(self, checkpoint_dir: str = "/var/lib/dgcm/ray-checkpoints") -> None:
        self.checkpoint_dir = Path(checkpoint_dir)
        self.history: dict[str, list[CheckpointState]] = {}

    def on_step_checkpoint(
        self,
        job_id: str,
        step: int,
        state_payload: dict[str, object],
    ) -> CheckpointState:
        if not job_id:
            raise ValueError("job_id is required")
        if step < 0:
            raise ValueError("step must be non-negative")

        job_dir = self.checkpoint_dir / job_id
        job_dir.mkdir(parents=True, exist_ok=True)

        serialized = json.dumps(
            {"job_id": job_id, "step": step, "state": state_payload},
            sort_keys=True,
        ).encode("utf-8")
        checksum = hashlib.sha256(serialized).hexdigest()
        ckpt_id = f"{job_id}-step-{step}"
        artifact_path = job_dir / f"step_{step}.ckpt.json"
        artifact_path.write_bytes(serialized)

        record = CheckpointState(
            checkpoint_id=ckpt_id,
            job_id=job_id,
            step=step,
            artifact_path=str(artifact_path),
            checksum=checksum,
            saved_at=datetime.now(timezone.utc),
        )
        self.history.setdefault(job_id, []).append(record)
        return record

    def latest_checkpoint(self, job_id: str) -> CheckpointState | None:
        checkpoints = self.history.get(job_id) or []
        if not checkpoints:
            return None
        return checkpoints[-1]