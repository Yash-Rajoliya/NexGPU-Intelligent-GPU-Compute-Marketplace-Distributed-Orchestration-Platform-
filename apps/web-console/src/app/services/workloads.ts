import type { CreateWorkloadRequest, Workload } from "../types/workload";
import { apiRequest } from "./api";

export function listWorkloads(signal?: AbortSignal): Promise<Workload[]> {
  return apiRequest<Workload[]>("/v1/workloads", { signal });
}

export function getWorkload(id: string): Promise<Workload> {
  return apiRequest<Workload>(`/v1/workloads/${encodeURIComponent(id)}`);
}

export function createWorkload(request: CreateWorkloadRequest): Promise<Workload> {
  return apiRequest<Workload>("/v1/workloads", { method: "POST", body: request });
}

export function cancelWorkload(id: string): Promise<Workload> {
  return apiRequest<Workload>(
    `/v1/workloads/${encodeURIComponent(id)}/cancel`,
    { method: "POST" },
  );
}