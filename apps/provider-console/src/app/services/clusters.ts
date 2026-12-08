import { apiRequest } from "./api";
import type { Cluster, CreateClusterRequest } from "../types/cluster";

type Collection<T> = T[] | { items?: T[]; content?: T[] };

function unwrap<T>(response: Collection<T>): T[] {
  if (Array.isArray(response)) return response;
  return response.items ?? response.content ?? [];
}

export async function listClusters(): Promise<Cluster[]> {
  const response = await apiRequest<Collection<Cluster>>("/v1/providers/me/clusters");
  return unwrap(response);
}

export function createCluster(input: CreateClusterRequest): Promise<Cluster> {
  return apiRequest<Cluster>("/v1/providers/me/clusters", {
    method: "POST",
    body: input,
  });
}

export function getCluster(clusterId: string): Promise<Cluster> {
  return apiRequest<Cluster>(`/v1/clusters/${encodeURIComponent(clusterId)}`);
}