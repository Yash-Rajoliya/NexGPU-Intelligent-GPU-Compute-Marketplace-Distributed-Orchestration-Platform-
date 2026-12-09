export type HealthState = "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "OFFLINE";

export interface RegionSummary {
  region: string;
  label?: string;
  status: HealthState;
  totalClusters: number;
  healthyClusters: number;
  totalNodes: number;
  onlineNodes: number;
  totalGpus: number;
  availableGpus: number;
  spotPriceAvgUsd?: number;
}

export interface ClusterSummary {
  id: string;
  name: string;
  providerId: string;
  region: string;
  zone?: string;
  status: HealthState;
  totalNodes: number;
  healthyNodes: number;
  totalGpus: number;
  availableGpus: number;
  avgGpuTempC?: number;
  heartbeatLagMs?: number;
}

export interface NodeSummary {
  id: string;
  hostname: string;
  clusterId: string;
  region: string;
  gpuModel: string;
  totalGpus: number;
  allocatedGpus: number;
  status: "ONLINE" | "DRAINING" | "CORDONED" | "OFFLINE" | "DEGRADED";
  cpuUtilizationPct?: number;
  memoryUtilizationPct?: number;
  lastHeartbeatAt?: string;
}

export interface GpuDeviceSummary {
  id: string;
  index: number;
  nodeId: string;
  clusterId: string;
  region: string;
  model: string;
  memoryMiB: number;
  utilizationPct: number;
  temperatureC: number;
  eccErrors: number;
  health: "HEALTHY" | "DEGRADED" | "UNHEALTHY";
  allocated: boolean;
  workloadId?: string | null;
}

export interface PlatformServiceStatus {
  name: string;
  namespace: string;
  tier: "edge" | "core" | "compute-control" | "observability";
  status: HealthState;
  readyReplicas: number;
  desiredReplicas: number;
  version?: string;
  p99LatencyMs?: number;
  errorRatePct?: number;
}

export interface MarketPoint {
  timestamp: string;
  region: string;
  gpuModel: string;
  clearingPriceUsd: number;
  activeListings: number;
  openBids: number;
  utilizationPct: number;
}