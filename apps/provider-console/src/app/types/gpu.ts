export type GpuHealth = "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "UNKNOWN";

export interface Gpu {
  id: string;
  clusterId: string;
  name: string;
  model: string;
  memoryMiB: number;
  health: GpuHealth;
  allocated: boolean;
  utilizationPercent?: number;
  temperatureCelsius?: number;
  lastSeenAt?: string;
}