export type InvoiceStatus =
  | "draft"
  | "pending"
  | "paid"
  | "overdue"
  | "void";

export interface Invoice {
  id: string;
  number: string;
  periodStart: string;
  periodEnd: string;
  subtotal: number;
  tax: number;
  total: number;
  currency: string;
  status: InvoiceStatus;
  issuedAt: string;
  dueAt?: string | null;
  paidAt?: string | null;
}

export interface UsageRecord {
  id: string;
  workloadId: string;
  resourceType: string;
  quantity: number;
  unit: string;
  unitPrice: number;
  totalCost: number;
  currency: string;
  startedAt: string;
  endedAt?: string | null;
}

export interface BillingSummary {
  currency: string;
  currentPeriodCost: number;
  outstandingBalance: number;
  lastInvoiceTotal: number;
  nextInvoiceDate?: string | null;
  updatedAt: string;
}