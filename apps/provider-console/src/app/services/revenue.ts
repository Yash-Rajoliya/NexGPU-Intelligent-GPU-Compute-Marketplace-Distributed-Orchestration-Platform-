import { apiRequest } from "./api";
import type { RevenueSummary } from "../types/revenue";

export function getRevenue(from?: string, to?: string): Promise<RevenueSummary> {
  const query = new URLSearchParams();
  if (from) query.set("from", from);
  if (to) query.set("to", to);

  const suffix = query.size ? `?${query.toString()}` : "";
  return apiRequest<RevenueSummary>(`/v1/providers/me/revenue${suffix}`);
}