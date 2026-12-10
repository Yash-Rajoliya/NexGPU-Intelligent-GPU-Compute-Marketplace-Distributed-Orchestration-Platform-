import { operatorApiRequest } from "./api";
import type {
  PlacementRecord,
  QueueBucketMetric,
  SchedulerHealthStatus,
  SchedulerStrategy,
} from "../types/scheduler";

export function getSchedulerHealth(
  token?: string | null,
  signal?: AbortSignal,
): Promise<SchedulerHealthStatus> {
  return operatorApiRequest<SchedulerHealthStatus>("/v1/ops/scheduler/health", {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/scheduler/health:${token ?? ""}`,
  });
}

export function listQueueBuckets(
  token?: string | null,
  signal?: AbortSignal,
): Promise<QueueBucketMetric[]> {
  return operatorApiRequest<QueueBucketMetric[]>("/v1/ops/scheduler/queue", {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/scheduler/queue:${token ?? ""}`,
  });
}

export function listRecentPlacements(
  limit = 25,
  token?: string | null,
  signal?: AbortSignal,
): Promise<PlacementRecord[]> {
  const safeLimit = Math.max(1, Math.min(250, Math.floor(limit)));
  const query = `?limit=${encodeURIComponent(String(safeLimit))}`;
  return operatorApiRequest<PlacementRecord[]>(
    `/v1/ops/scheduler/placements${query}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/ops/scheduler/placements${query}:${token ?? ""}`,
    },
  );
}

export function updateSchedulerStrategy(
  strategy: SchedulerStrategy,
  preemptionEnabled: boolean,
  token?: string | null,
  signal?: AbortSignal,
): Promise<SchedulerHealthStatus> {
  return operatorApiRequest<SchedulerHealthStatus>(
    "/v1/ops/scheduler/strategy",
    {
      method: "PUT",
      token,
      body: { strategy, preemptionEnabled },
      signal,
    },
  );
}

export function triggerSchedulerCycle(
  token?: string | null,
  signal?: AbortSignal,
): Promise<{ triggeredAt: string; evaluatedJobs: number }> {
  return operatorApiRequest<{ triggeredAt: string; evaluatedJobs: number }>(
    "/v1/ops/scheduler/trigger",
    {
      method: "POST",
      token,
      signal,
    },
  );
}