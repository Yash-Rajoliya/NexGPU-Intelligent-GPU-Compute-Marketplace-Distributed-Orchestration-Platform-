export type ProviderWorkloadStatus =
  | "PENDING"
  | "QUEUED"
  | "SCHEDULED"
  | "RUNNING"
  | "CHECKPOINTING"
  | "SUCCEEDED"
  | "FAILED"
  | "CANCELLED";

export interface ProviderWorkload {
  id: string;
  tenantId: string;
  name: string;
  image: string;
  status: ProviderWorkloadStatus;
  clusterId?: string;
  gpuCount: number;
  createdAt: string;
  startedAt?: string;
  completedAt?: string;
  hourlyCost?: number;
  currency?: string;
}