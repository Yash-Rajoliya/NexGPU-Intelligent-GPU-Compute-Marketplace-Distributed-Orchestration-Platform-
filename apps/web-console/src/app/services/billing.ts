import type { BillingSummary, Invoice, UsageRecord } from "../types/billing";
import { apiRequest } from "./api";

export function getBillingSummary(): Promise<BillingSummary> {
  return apiRequest<BillingSummary>("/v1/billing/summary");
}

export function listInvoices(): Promise<Invoice[]> {
  return apiRequest<Invoice[]>("/v1/billing/invoices");
}

export function getInvoice(id: string): Promise<Invoice> {
  return apiRequest<Invoice>(`/v1/billing/invoices/${encodeURIComponent(id)}`);
}

export function listUsage(from?: string, to?: string): Promise<UsageRecord[]> {
  const params = new URLSearchParams();
  if (from) params.set("from", from);
  if (to) params.set("to", to);
  const query = params.size ? `?${params.toString()}` : "";
  return apiRequest<UsageRecord[]>(`/v1/billing/usage${query}`);
}