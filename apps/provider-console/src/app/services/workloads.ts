import { apiRequest } from "./api";
import type { ProviderWorkload } from "../types/workload";

type Collection<T> = T[] | { items?: T[]; content?: T[] };

export async function listProviderWorkloads(): Promise<ProviderWorkload[]> {
  const response = await apiRequest<Collection<ProviderWorkload>>(
    "/v1/providers/me/workloads",
  );

  if (Array.isArray(response)) return response;
  return response.items ?? response.content ?? [];
}