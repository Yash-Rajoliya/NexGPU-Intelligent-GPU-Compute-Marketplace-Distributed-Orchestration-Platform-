import type { Checkpoint } from "../types/checkpoint";
import { apiRequest } from "./api";

export function listCheckpoints(workloadId?: string): Promise<Checkpoint[]> {
  const query = workloadId
    ? `?workloadId=${encodeURIComponent(workloadId)}`
    : "";
  return apiRequest<Checkpoint[]>(`/v1/checkpoints${query}`);
}

export function createCheckpoint(workloadId: string): Promise<Checkpoint> {
  return apiRequest<Checkpoint>("/v1/checkpoints", {
    method: "POST",
    body: { workloadId },
  });
}

export function getCheckpoint(id: string): Promise<Checkpoint> {
  return apiRequest<Checkpoint>(`/v1/checkpoints/${encodeURIComponent(id)}`);
}

export function requestCheckpointRestore(id: string): Promise<Checkpoint> {
  return apiRequest<Checkpoint>(
    `/v1/checkpoints/${encodeURIComponent(id)}/restore`,
    { method: "POST" },
  );
}