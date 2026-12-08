export type NodeStatus = "ONLINE" | "DRAINING" | "CORDONED" | "OFFLINE" | "DEGRADED";
export type GpuHealthStatus = "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "UNKNOWN";

export interface ProviderGpuDevice {
  id: string;
  index: number;
  nodeId: string;
  clusterId: string;
  model: string;
  memoryMiB: number;
  usedMemoryMiB?: number;
  utilizationPct: number;
  temperatureC: number;
  powerWatts?: number;
  eccErrors: number;
  health: GpuHealthStatus;
  allocated: boolean;
  allocatedWorkloadId?: string | null;
}

export interface ProviderNode {
  id: string;
  hostname: string;
  clusterId: string;
  region: string;
  ipAddress?: string;
  gpuModel: string;
  totalGpus: number;
  allocatedGpus: number;
  status: NodeStatus;
  uptime: string;
  kernelVersion?: string;
  driverVersion?: string;
  agentVersion?: string;
  cpuUtilizationPct?: number;
  memoryUtilizationPct?: number;
  lastHeartbeatAt?: string;
  gpus?: ProviderGpuDevice[];
}

export interface NodeDrainRequest {
  reason?: string;
  graceful?: boolean;
}