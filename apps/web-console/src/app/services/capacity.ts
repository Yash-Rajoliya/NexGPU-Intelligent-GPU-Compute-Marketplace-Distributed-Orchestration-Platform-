import type { CapacitySummary, Cluster } from "../types/capacity";
import { apiRequest } from "./api";

export function getCapacitySummary(): Promise<CapacitySummary> {
  return apiRequest<CapacitySummary>("/v1/capacity/summary");
}

export function listClusters(): Promise<Cluster[]> {
  return apiRequest<Cluster[]>("/v1/capacity/clusters");
}

export function getCluster(id: string): Promise<Cluster> {
  return apiRequest<Cluster>(`/v1/capacity/clusters/${encodeURIComponent(id)}`);
}