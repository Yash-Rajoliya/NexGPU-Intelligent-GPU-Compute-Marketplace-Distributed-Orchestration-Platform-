import type { CreateWorkloadRequest, Workload } from "../types/workload";
import { apiRequest } from "./api";

export function listWorkloads(
  token?: string | null,
  signal?: AbortSignal,
): Promise<Workload[]> {
  return apiRequest<Workload[]>("/v1/workloads", {
    token,
    signal,
    dedupeKey: `GET:/v1/workloads:${token ?? ""}`,
  });
}

export function getWorkload(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Workload> {
  return apiRequest<Workload>(`/v1/workloads/${encodeURIComponent(id)}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/workloads/${encodeURIComponent(id)}:${token ?? ""}`,
  });
}

export function createWorkload(
  request: CreateWorkloadRequest,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Workload> {
  return apiRequest<Workload>("/v1/workloads", {
    method: "POST",
    token,
    body: request,
    signal,
  });
}

export function cancelWorkload(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Workload> {
  return apiRequest<Workload>(
    `/v1/workloads/${encodeURIComponent(id)}/cancel`,
    {
      method: "POST",
      token,
      signal,
    },
  );
}