import type { ProviderWorkloadStatus } from "../../types/workload";
import { Badge, type BadgeVariant } from "../common/Badge";

const variants: Record<ProviderWorkloadStatus, BadgeVariant> = {
  PENDING: "neutral",
  QUEUED: "neutral",
  SCHEDULED: "info",
  RUNNING: "success",
  CHECKPOINTING: "warning",
  SUCCEEDED: "success",
  FAILED: "danger",
  CANCELLED: "neutral",
};

export function WorkloadStatus({ status }: { status: ProviderWorkloadStatus }) {
  return <Badge variant={variants[status]}>{status.replaceAll("_", " ")}</Badge>;
}