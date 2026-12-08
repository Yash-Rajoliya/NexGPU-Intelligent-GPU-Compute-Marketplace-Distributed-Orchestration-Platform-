export type WorkloadStatus =
  | "PENDING"
  | "QUEUED"
  | "SCHEDULED"
  | "RUNNING"
  | "CHECKPOINTING"
  | "SUCCEEDED"
  | "FAILED"
  | "CANCELLED";

export interface WorkloadResources {
  gpuCount: number;
  region?: string;
  gpuType?: string;
  cpuCores?: number;
  memoryGiB?: number;
  storageGiB?: number;
}

export interface Workload {
  id: string;
  tenantId: string;
  name: string;
  image: string;
  command?: string[];
  status: WorkloadStatus;
  resources: WorkloadResources;
  createdAt: string;
  updatedAt: string;
  startedAt?: string | null;
  completedAt?: string | null;
  failureReason?: string | null;
  clusterId?: string | null;
  costEstimate?: number | null;
  currency?: string;
}

export interface CreateWorkloadRequest {
  name: string;
  image: string;
  command?: string[];
  resources: WorkloadResources;
}