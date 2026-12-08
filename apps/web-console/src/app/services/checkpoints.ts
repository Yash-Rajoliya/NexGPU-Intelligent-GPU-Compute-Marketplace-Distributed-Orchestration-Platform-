import type { Checkpoint } from "../types/checkpoint";
import { apiRequest } from "./api";

export function listCheckpoints(
  workloadId?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Checkpoint[]> {
  const query = workloadId
    ? `?workloadId=${encodeURIComponent(workloadId)}`
    : "";
  return apiRequest<Checkpoint[]>(`/v1/checkpoints${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/checkpoints${query}:${token ?? ""}`,
  });
}

export function createCheckpoint(
  workloadId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Checkpoint> {
  return apiRequest<Checkpoint>("/v1/checkpoints", {
    method: "POST",
    token,
    body: { workloadId },
    signal,
  });
}

export function getCheckpoint(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Checkpoint> {
  return apiRequest<Checkpoint>(`/v1/checkpoints/${encodeURIComponent(id)}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/checkpoints/${encodeURIComponent(id)}:${token ?? ""}`,
  });
}

export function requestCheckpointRestore(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Checkpoint> {
  return apiRequest<Checkpoint>(
    `/v1/checkpoints/${encodeURIComponent(id)}/restore`,
    {
      method: "POST",
      token,
      signal,
    },
  );
}