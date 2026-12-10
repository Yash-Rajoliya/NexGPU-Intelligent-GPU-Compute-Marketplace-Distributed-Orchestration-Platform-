import { operatorApiRequest } from "./api";
import type {
  ClusterSummary,
  GpuDeviceSummary,
  MarketPoint,
  NodeSummary,
  PlatformServiceStatus,
  RegionSummary,
} from "../types/operations";

function normalizeRegion(region?: string): string | undefined {
  if (!region) return undefined;
  const trimmed = region.trim();
  if (!trimmed || trimmed.toUpperCase() === "ALL") return undefined;
  return trimmed;
}

export function listRegions(
  token?: string | null,
  signal?: AbortSignal,
): Promise<RegionSummary[]> {
  return operatorApiRequest<RegionSummary[]>("/v1/ops/regions", {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/regions:${token ?? ""}`,
  });
}

export function listOpsClusters(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ClusterSummary[]> {
  const normRegion = normalizeRegion(region);
  const query = normRegion ? `?region=${encodeURIComponent(normRegion)}` : "";
  return operatorApiRequest<ClusterSummary[]>(`/v1/ops/clusters${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/clusters${query}:${token ?? ""}`,
  });
}

export function listOpsNodes(
  clusterId?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<NodeSummary[]> {
  const trimmed = clusterId?.trim();
  const query = trimmed ? `?clusterId=${encodeURIComponent(trimmed)}` : "";
  return operatorApiRequest<NodeSummary[]>(`/v1/ops/nodes${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/nodes${query}:${token ?? ""}`,
  });
}

export function listOpsGpus(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<GpuDeviceSummary[]> {
  const normRegion = normalizeRegion(region);
  const query = normRegion ? `?region=${encodeURIComponent(normRegion)}` : "";
  return operatorApiRequest<GpuDeviceSummary[]>(`/v1/ops/gpus${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/gpus${query}:${token ?? ""}`,
  });
}

export function listPlatformServices(
  token?: string | null,
  signal?: AbortSignal,
): Promise<PlatformServiceStatus[]> {
  return operatorApiRequest<PlatformServiceStatus[]>("/v1/ops/services", {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/services:${token ?? ""}`,
  });
}

export function getMarketTelemetry(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<MarketPoint[]> {
  const normRegion = normalizeRegion(region);
  const query = normRegion ? `?region=${encodeURIComponent(normRegion)}` : "";
  return operatorApiRequest<MarketPoint[]>(`/v1/ops/market/telemetry${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/market/telemetry${query}:${token ?? ""}`,
  });
}