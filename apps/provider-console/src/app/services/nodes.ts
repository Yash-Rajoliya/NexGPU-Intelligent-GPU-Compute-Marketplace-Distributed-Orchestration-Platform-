import type {
  NodeDrainRequest,
  ProviderGpuDevice,
  ProviderNode,
} from "../types/node";
import { apiRequest } from "./api";

export function listNodes(
  clusterId?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderNode[]> {
  const query = clusterId
    ? `?clusterId=${encodeURIComponent(clusterId)}`
    : "";
  return apiRequest<ProviderNode[]>(`/v1/provider/nodes${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/provider/nodes${query}:${token ?? ""}`,
  });
}

export function getNode(
  nodeId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderNode> {
  return apiRequest<ProviderNode>(
    `/v1/provider/nodes/${encodeURIComponent(nodeId)}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/provider/nodes/${encodeURIComponent(nodeId)}:${token ?? ""}`,
    },
  );
}

export function drainNode(
  nodeId: string,
  request: NodeDrainRequest = { graceful: true },
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderNode> {
  return apiRequest<ProviderNode>(
    `/v1/provider/nodes/${encodeURIComponent(nodeId)}/drain`,
    {
      method: "POST",
      token,
      body: request,
      signal,
    },
  );
}

export function uncordonNode(
  nodeId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderNode> {
  return apiRequest<ProviderNode>(
    `/v1/provider/nodes/${encodeURIComponent(nodeId)}/uncordon`,
    {
      method: "POST",
      token,
      signal,
    },
  );
}

export function listNodeGpus(
  nodeId?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderGpuDevice[]> {
  const path = nodeId
    ? `/v1/provider/nodes/${encodeURIComponent(nodeId)}/gpus`
    : "/v1/provider/gpus";
  return apiRequest<ProviderGpuDevice[]>(path, {
    token,
    signal,
    dedupeKey: `GET:${path}:${token ?? ""}`,
  });
}

export function resetGpuEccErrors(
  gpuId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<ProviderGpuDevice> {
  return apiRequest<ProviderGpuDevice>(
    `/v1/provider/gpus/${encodeURIComponent(gpuId)}/reset-ecc`,
    {
      method: "POST",
      token,
      signal,
    },
  );
}