import type { CapacitySummary, Cluster } from "../types/capacity";
import { apiRequest } from "./api";

export function getCapacitySummary(
  token?: string | null,
  signal?: AbortSignal,
): Promise<CapacitySummary> {
  return apiRequest<CapacitySummary>("/v1/capacity/summary", {
    token,
    signal,
    dedupeKey: `GET:/v1/capacity/summary:${token ?? ""}`,
  });
}

export function listClusters(
  token?: string | null,
  signal?: AbortSignal,
): Promise<Cluster[]> {
  return apiRequest<Cluster[]>("/v1/capacity/clusters", {
    token,
    signal,
    dedupeKey: `GET:/v1/capacity/clusters:${token ?? ""}`,
  });
}

export function getCluster(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Cluster> {
  return apiRequest<Cluster>(`/v1/capacity/clusters/${encodeURIComponent(id)}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/capacity/clusters/${encodeURIComponent(id)}:${token ?? ""}`,
  });
}