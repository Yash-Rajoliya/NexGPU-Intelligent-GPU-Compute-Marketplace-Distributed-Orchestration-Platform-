import { apiRequest } from "./api";

export interface ProviderRateRule {
  id: string;
  gpuModel: string;
  region: string;
  floorPriceUsd: number;
  spotPriceUsd: number;
  autoFloorEnabled: boolean;
  updatedAt?: string;
}

export interface UpsertRateRuleRequest {
  gpuModel: string;
  region: string;
  floorPriceUsd: number;
  spotPriceUsd: number;
  autoFloorEnabled: boolean;
  reason?: string;
}

export interface RateChangeAudit {
  id: string;
  gpuModel: string;
  region: string;
  previousPriceUsd: number;
  newPriceUsd: number;
  changedAt: string;
  changedBy: string;
  reason?: string;
}

export function listRateRules(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderRateRule[]> {
  const query = region ? `?region=${encodeURIComponent(region)}` : "";
  return apiRequest<ProviderRateRule[]>(`/v1/provider/pricing/rates${query}`, {
    token,
    signal,
  });
}

export function upsertRateRule(
  payload: UpsertRateRuleRequest,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderRateRule> {
  return apiRequest<ProviderRateRule>("/v1/provider/pricing/rates", {
    method: "PUT",
    token,
    body: payload,
    signal,
  });
}

export function publishRateCard(
  region?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<{ publishedAt: string; count: number }> {
  return apiRequest<{ publishedAt: string; count: number }>(
    "/v1/provider/pricing/publish",
    {
      method: "POST",
      token,
      body: region ? { region } : {},
      signal,
    },
  );
}

export function listPriceHistory(
  token?: string | null,
  signal?: AbortSignal,
): Promise<RateChangeAudit[]> {
  return apiRequest<RateChangeAudit[]>("/v1/provider/pricing/history", {
    token,
    signal,
  });
}