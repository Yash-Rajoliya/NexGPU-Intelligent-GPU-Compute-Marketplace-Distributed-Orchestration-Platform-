import { apiRequest } from "./api";
import type { Gpu } from "../types/gpu";

type Collection<T> = T[] | { items?: T[]; content?: T[] };

function unwrap<T>(response: Collection<T>): T[] {
  if (Array.isArray(response)) return response;
  return response.items ?? response.content ?? [];
}

export async function listGpus(clusterId?: string): Promise<Gpu[]> {
  const query = clusterId
    ? `?clusterId=${encodeURIComponent(clusterId)}`
    : "";
  const response = await apiRequest<Collection<Gpu>>(
    `/v1/providers/me/gpus${query}`,
  );
  return unwrap(response);
}