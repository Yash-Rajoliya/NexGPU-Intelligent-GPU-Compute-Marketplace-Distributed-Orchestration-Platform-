import { apiRequest } from "./api";

export interface ProviderEarningsSummary {
  grossRevenueUsd: number;
  platformFeeUsd: number;
  netEarningsUsd: number;
  pendingPayoutUsd: number;
  totalGpuHours: number;
  takeRatePct: number;
  currency: string;
}

export interface ProviderPayout {
  id: string;
  period: string;
  gpuHours: number;
  grossUsd: number;
  platformFeeUsd: number;
  netUsd: number;
  status: "SETTLED" | "PENDING" | "PROCESSING" | "FAILED";
  settledAt?: string;
}

export interface RevenueSeriesPoint {
  date: string;
  grossUsd: number;
  netUsd: number;
  gpuHours: number;
}

export function getEarningsSummary(
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderEarningsSummary> {
  return apiRequest<ProviderEarningsSummary>("/v1/provider/earnings/summary", {
    token,
    signal,
  });
}

export function listPayouts(
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderPayout[]> {
  return apiRequest<ProviderPayout[]>("/v1/provider/earnings/payouts", {
    token,
    signal,
  });
}

export function getRevenueSeries(
  from?: string,
  to?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<RevenueSeriesPoint[]> {
  const params = new URLSearchParams();
  if (from) params.set("from", from);
  if (to) params.set("to", to);
  const query = params.size ? `?${params.toString()}` : "";
  return apiRequest<RevenueSeriesPoint[]>(
    `/v1/provider/earnings/revenue${query}`,
    {
      token,
      signal,
    },
  );
}