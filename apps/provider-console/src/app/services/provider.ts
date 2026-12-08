import { apiRequest } from "./api";
import type {
  ProviderMetrics,
  ProviderProfile,
  UpdateProviderRequest,
} from "../types/provider";

export function getProvider(): Promise<ProviderProfile> {
  return apiRequest<ProviderProfile>("/v1/providers/me");
}

export function updateProvider(
  input: UpdateProviderRequest,
): Promise<ProviderProfile> {
  return apiRequest<ProviderProfile>("/v1/providers/me", {
    method: "PATCH",
    body: input,
  });
}

export function getProviderMetrics(): Promise<ProviderMetrics> {
  return apiRequest<ProviderMetrics>("/v1/providers/me/metrics");
}