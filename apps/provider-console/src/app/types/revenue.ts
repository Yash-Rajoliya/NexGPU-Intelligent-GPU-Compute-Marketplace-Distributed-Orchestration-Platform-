export interface RevenuePoint {
  date: string;
  amount: number;
}

export interface EarningsRecord {
  id: string;
  workloadId?: string;
  description: string;
  amount: number;
  currency: string;
  status: "PENDING" | "SETTLED" | "FAILED" | "REVERSED";
  createdAt: string;
}

export interface RevenueSummary {
  currency: string;
  totalRevenue: number;
  pendingRevenue: number;
  settledRevenue: number;
  periodStart?: string;
  periodEnd?: string;
  history: RevenuePoint[];
  records?: EarningsRecord[];
}