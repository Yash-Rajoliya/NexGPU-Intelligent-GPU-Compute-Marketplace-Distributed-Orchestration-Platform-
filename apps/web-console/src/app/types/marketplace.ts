export type BidStatus =
  | "PENDING"
  | "ACCEPTED"
  | "REJECTED"
  | "CANCELLED"
  | "EXPIRED";

export interface MarketListing {
  id: string;
  providerId: string;
  clusterId?: string;
  region: string;
  gpuType: string;
  availableGpuCount: number;
  hourlyPrice: number;
  currency: string;
  availability: "AVAILABLE" | "LIMITED" | "UNAVAILABLE";
  updatedAt: string;
}

export interface Bid {
  id: string;
  listingId: string;
  workloadId?: string;
  gpuCount: number;
  maxHourlyPrice: number;
  currency: string;
  status: BidStatus;
  createdAt: string;
  expiresAt?: string | null;
}

export interface CreateBidRequest {
  listingId: string;
  workloadId?: string;
  gpuCount: number;
  maxHourlyPrice: number;
  currency: string;
  expiresAt?: string;
}