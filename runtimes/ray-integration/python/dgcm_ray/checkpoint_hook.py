from __future__ import annotations

import hashlib
import json
import os
import tempfile
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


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
        state_payload: dict[str, Any] | None,
    ) -> CheckpointState:
        clean_job_id = str(job_id or "").strip()
        if not clean_job_id:
            raise ValueError("job_id is required")
        if step < 0:
            raise ValueError("step must be non-negative")

        job_dir = self.checkpoint_dir / clean_job_id
        job_dir.mkdir(parents=True, exist_ok=True)

        safe_state = state_payload if isinstance(state_payload, dict) else {}
        serialized = json.dumps(
            {"job_id": clean_job_id, "step": int(step), "state": safe_state},
            sort_keys=True,
            default=str,
        ).encode("utf-8")
        checksum = hashlib.sha256(serialized).hexdigest()
        ckpt_id = f"{clean_job_id}-step-{int(step)}"
        artifact_path = job_dir / f"step_{int(step)}.ckpt.json"

        # Atomic write via temp file + replace to prevent partial/corrupted checkpoints
        fd, tmp_name = tempfile.mkstemp(prefix=f".step_{int(step)}_", suffix=".tmp", dir=str(job_dir))
        try:
            with os.fdopen(fd, "wb") as tmp_file:
                tmp_file.write(serialized)
                tmp_file.flush()
                os.fsync(tmp_file.fileno())
            os.replace(tmp_name, artifact_path)
        except Exception:
            if os.path.exists(tmp_name):
                try:
                    os.remove(tmp_name)
                except OSError:
                    pass
            raise

        record = CheckpointState(
            checkpoint_id=ckpt_id,
            job_id=clean_job_id,
            step=int(step),
            artifact_path=str(artifact_path),
            checksum=checksum,
            saved_at=datetime.now(timezone.utc),
        )

        existing_list = self.history.setdefault(clean_job_id, [])
        replaced = False
        for idx, existing in enumerate(existing_list):
            if existing.step == record.step:
                existing_list[idx] = record
                replaced = True
                break
        if not replaced:
            existing_list.append(record)
            existing_list.sort(key=lambda item: item.step)

        return record

    def verify_checkpoint(self, checkpoint: CheckpointState) -> bool:
        path = Path(checkpoint.artifact_path)
        if not path.is_file():
            return False
        raw = path.read_bytes()
        digest = hashlib.sha256(raw).hexdigest()
        return digest == checkpoint.checksum

    def latest_checkpoint(self, job_id: str) -> CheckpointState | None:
        clean_job_id = str(job_id or "").strip()
        checkpoints = self.history.get(clean_job_id) or []
        for record in reversed(checkpoints):
            if self.verify_checkpoint(record):
                return record
        return None