from __future__ import annotations

from dataclasses import dataclass
from enum import Enum


class FailureAction(str, Enum):
    RETRY_WITH_CHECKPOINT = "RETRY_WITH_CHECKPOINT"
    RESCHEDULE_CLUSTER = "RESCHEDULE_CLUSTER"
    FAIL_PERMANENT = "FAIL_PERMANENT"


@dataclass(frozen=True)
class FailureDecision:
    job_id: str
    attempt: int
    action: FailureAction
    reason: str
    restore_checkpoint_id: str | None = None


class RayFailureHandler:
    def __init__(self, max_retries: int = 3) -> None:
        self.max_retries = max(0, int(max_retries))

    def handle_failure(
        self,
        job_id: str,
        attempt: int,
        error_type: str,
        latest_checkpoint_id: str | None = None,
    ) -> FailureDecision:
        norm_err = (error_type or "UNKNOWN").strip().upper()
        if attempt >= self.max_retries:
            return FailureDecision(
                job_id=job_id,
                attempt=attempt,
                action=FailureAction.FAIL_PERMANENT,
                reason=f"max retries ({self.max_retries}) reached after error {norm_err}",
                restore_checkpoint_id=latest_checkpoint_id,
            )

        if norm_err in {"NODE_LOST", "GPU_UNHEALTHY", "PREEMPTED"}:
            return FailureDecision(
                job_id=job_id,
                attempt=attempt,
                action=FailureAction.RESCHEDULE_CLUSTER,
                reason=f"recoverable cluster/node fault ({norm_err}); rescheduling",
                restore_checkpoint_id=latest_checkpoint_id,
            )

        return FailureDecision(
            job_id=job_id,
            attempt=attempt,
            action=FailureAction.RETRY_WITH_CHECKPOINT,
            reason=f"transient execution fault ({norm_err}); retrying from checkpoint",
            restore_checkpoint_id=latest_checkpoint_id,
        )