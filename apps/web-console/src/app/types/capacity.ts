export type GpuHealth = "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "UNKNOWN";

export interface CapacitySummary {
  totalGpus: number;
  availableGpus: number;
  allocatedGpus: number;
  unhealthyGpus: number;
  utilizationPercent: number;
  updatedAt: string;
}

export interface Gpu {
  id: string;
  clusterId: string;
  name: string;
  model: string;
  memoryMiB: number;
  health: GpuHealth;
  allocated: boolean;
}

export interface Cluster {
  id: string;
  providerId: string;
  name: string;
  region: string;
  status: "ONLINE" | "DEGRADED" | "OFFLINE" | "PROVISIONING";
  gpuCount: number;
  availableGpuCount: number;
  gpus?: Gpu[];
  createdAt: string;
  updatedAt: string;
}