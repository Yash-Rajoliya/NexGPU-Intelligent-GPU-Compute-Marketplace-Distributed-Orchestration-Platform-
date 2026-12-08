export type ClusterStatus =
  | "ONLINE"
  | "DEGRADED"
  | "OFFLINE"
  | "PROVISIONING";

export interface Cluster {
  id: string;
  providerId: string;
  name: string;
  region: string;
  status: ClusterStatus;
  gpuCount: number;
  availableGpuCount: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateClusterRequest {
  name: string;
  region: string;
  description?: string;
}