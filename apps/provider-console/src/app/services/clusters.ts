import { apiRequest } from "./api";

export type ClusterStatus = "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "OFFLINE";

export interface ProviderCluster {
  id: string;
  name: string;
  region: string;
  zone?: string;
  status: ClusterStatus;
  totalNodes: number;
  healthyNodes: number;
  totalGpus: number;
  availableGpus: number;
  healthyGpus: number;
  avgGpuTempC?: number;
  heartbeatLagMs?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateClusterRequest {
  name: string;
  region: string;
  zone?: string;
  totalNodes?: number;
  totalGpus?: number;
}

export function listClusters(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderCluster[]> {
  const query = region ? `?region=${encodeURIComponent(region)}` : "";
  return apiRequest<ProviderCluster[]>(`/v1/provider/clusters${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/provider/clusters${query}:${token ?? ""}`,
  });
}

export function getCluster(
  clusterId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderCluster> {
  return apiRequest<ProviderCluster>(
    `/v1/provider/clusters/${encodeURIComponent(clusterId)}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/provider/clusters/${encodeURIComponent(clusterId)}:${token ?? ""}`,
    },
  );
}

export function createCluster(
  payload: CreateClusterRequest,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderCluster> {
  return apiRequest<ProviderCluster>("/v1/provider/clusters", {
    method: "POST",
    token,
    body: payload,
    signal,
  });
}

export function syncClusterHeartbeat(
  clusterId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderCluster> {
  return apiRequest<ProviderCluster>(
    `/v1/provider/clusters/${encodeURIComponent(clusterId)}/heartbeat`,
    {
      method: "POST",
      token,
      signal,
    },
  );
}