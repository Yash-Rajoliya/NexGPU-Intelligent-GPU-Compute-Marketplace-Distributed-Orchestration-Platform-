import { operatorApiRequest } from "./api";

export interface CapacityAllocationPoint {
  timestamp: string;
  region: string;
  gpuModel: string;
  totalGpus: number;
  allocatedGpus: number;
  availableGpus: number;
  unhealthyGpus: number;
}

export interface CapacityPoolSummary {
  region: string;
  gpuModel: string;
  totalGpus: number;
  allocatedGpus: number;
  availableGpus: number;
  utilizationPct: number;
  avgSpotPriceUsd: number;
}

export function getCapacitySeries(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<CapacityAllocationPoint[]> {
  const query = region && region !== "ALL" ? `?region=${encodeURIComponent(region)}` : "";
  return operatorApiRequest<CapacityAllocationPoint[]>(
    `/v1/ops/capacity/timeseries${query}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/ops/capacity/timeseries${query}:${token ?? ""}`,
    },
  );
}

export function listCapacityPools(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<CapacityPoolSummary[]> {
  const query = region && region !== "ALL" ? `?region=${encodeURIComponent(region)}` : "";
  return operatorApiRequest<CapacityPoolSummary[]>(
    `/v1/ops/capacity/pools${query}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/ops/capacity/pools${query}:${token ?? ""}`,
    },
  );
}

export function rebalanceRegionCapacity(
  region: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<{ region: string; status: string; adjustedWorkloads: number }> {
  return operatorApiRequest<{
    region: string;
    status: string;
    adjustedWorkloads: number;
  }>("/v1/ops/capacity/rebalance", {
    method: "POST",
    token,
    body: { region },
    signal,
  });
}