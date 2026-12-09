export type SchedulerStrategy = "STRICT_PACK" | "SPREAD" | "BIN_PACK_PREEMPT";

export interface SchedulerHealthStatus {
  status: "HEALTHY" | "DEGRADED" | "UNHEALTHY";
  strategy: SchedulerStrategy;
  pollIntervalMs: number;
  preemptionEnabled: boolean;
  checkpointBeforePreempt: boolean;
  queueDepth: number;
  pendingPreemptions: number;
  schedulingLatencyP50Ms: number;
  schedulingLatencyP99Ms: number;
  placementsPerMinute: number;
  lastCycleAt?: string;
}

export interface QueueBucketMetric {
  priority: "HIGH" | "NORMAL" | "SPOT";
  gpuModel: string;
  queuedCount: number;
  oldestWaitSeconds: number;
  requestedGpus: number;
}

export interface PlacementRecord {
  id: string;
  workloadId: string;
  workloadName?: string;
  clusterId: string;
  nodeId: string;
  region: string;
  gpuModel: string;
  gpuCount: number;
  strategy: SchedulerStrategy;
  outcome: "PLACED" | "PREEMPTED" | "REJECTED" | "PENDING";
  decisionTimeMs: number;
  placedAt: string;
  reason?: string;
}