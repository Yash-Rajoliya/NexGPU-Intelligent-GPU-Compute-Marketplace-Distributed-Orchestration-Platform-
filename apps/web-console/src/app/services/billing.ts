import type { BillingSummary, Invoice, UsageRecord } from "../types/billing";
import { apiRequest } from "./api";

export function getBillingSummary(
  token?: string | null,
  signal?: AbortSignal,
): Promise<BillingSummary> {
  return apiRequest<BillingSummary>("/v1/billing/summary", {
    token,
    signal,
    dedupeKey: `GET:/v1/billing/summary:${token ?? ""}`,
  });
}

export function listInvoices(
  token?: string | null,
  signal?: AbortSignal,
): Promise<Invoice[]> {
  return apiRequest<Invoice[]>("/v1/billing/invoices", {
    token,
    signal,
    dedupeKey: `GET:/v1/billing/invoices:${token ?? ""}`,
  });
}

export function getInvoice(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Invoice> {
  return apiRequest<Invoice>(`/v1/billing/invoices/${encodeURIComponent(id)}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/billing/invoices/${encodeURIComponent(id)}:${token ?? ""}`,
  });
}

export function listUsage(
  from?: string,
  to?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<UsageRecord[]> {
  const params = new URLSearchParams();
  if (from) params.set("from", from);
  if (to) params.set("to", to);
  const query = params.size ? `?${params.toString()}` : "";
  return apiRequest<UsageRecord[]>(`/v1/billing/usage${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/billing/usage${query}:${token ?? ""}`,
  });
}