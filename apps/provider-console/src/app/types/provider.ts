export type ProviderStatus =
  | "PENDING"
  | "ACTIVE"
  | "SUSPENDED"
  | "REJECTED"
  | "INACTIVE";

export interface ProviderProfile {
  id: string;
  name: string;
  email?: string;
  region: string;
  status: ProviderStatus;
  organizationName?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface UpdateProviderRequest {
  name?: string;
  region?: string;
  organizationName?: string;
}

export interface ProviderMetrics {
  clusterCount: number;
  totalGpus: number;
  availableGpus: number;
  allocatedGpus: number;
  utilizationPercent: number;
  activeWorkloads: number;
  revenueToDate: number;
  currency: string;
  updatedAt: string;
}

export interface ProviderSession {
  accessToken: string;
  user: {
    id: string;
    tenantId?: string;
    email: string;
    displayName?: string;
    roles?: string[];
  };
}