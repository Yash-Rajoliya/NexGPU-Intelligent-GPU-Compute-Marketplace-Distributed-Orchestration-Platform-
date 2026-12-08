export const APP_NAME = "DGCM Console";

export const API_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL as string | undefined)?.replace(/\/+$/, "") ||
  "http://localhost:8080";

export const WS_BASE_URL =
  (import.meta.env.VITE_WS_BASE_URL as string | undefined)?.replace(/\/+$/, "") ||
  "ws://localhost:8080/ws";

export const STORAGE_KEYS = {
  AUTH_SESSION: "dgcm.console.auth.session",
  WORKLOAD_FILTERS: "dgcm.console.workloads.filters",
  MARKETPLACE_FILTERS: "dgcm.console.marketplace.filters",
  ACTIVE_REGION: "dgcm.console.region",
} as const;

export const SUPPORTED_REGIONS = [
  { label: "AP South (Mumbai)", value: "ap-south-1" },
  { label: "US East (N. Virginia)", value: "us-east-1" },
  { label: "EU West (Ireland)", value: "eu-west-1" },
] as const;

export const GPU_MODELS = [
  "H100",
  "A100-80GB",
  "A100-40GB",
  "L40S",
  "L4",
  "A10",
] as const;

export const WORKLOAD_STATUSES = [
  "QUEUED",
  "SCHEDULED",
  "RUNNING",
  "PREEMPTED",
  "SUCCEEDED",
  "FAILED",
  "CANCELLED",
] as const;

export const DEFAULT_PAGE_SIZE = 25;
export const DEFAULT_POLL_INTERVAL_MS = 5000;
export const REQUEST_TIMEOUT_MS = 15000;