import type { AlertSeverity } from "../components/alerts/AlertBadge";

export interface UserProfile {
  id: string;
  tenantId: string;
  email: string;
  displayName: string;
  roles?: string[];
  createdAt?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface Session {
  accessToken: string;
  user: UserProfile;
}

export interface Alert {
  id: string;
  title: string;
  message: string;
  severity: AlertSeverity;
  acknowledged: boolean;
  createdAt: string;
  acknowledgedAt?: string | null;
}