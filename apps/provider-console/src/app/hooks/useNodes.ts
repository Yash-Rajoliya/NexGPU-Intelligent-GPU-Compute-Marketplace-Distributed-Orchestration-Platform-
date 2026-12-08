import { useCallback, useEffect, useRef, useState } from "react";
import * as nodesService from "../services/nodes";
import { providerStore } from "../store/providerStore";
import type { NodeDrainRequest, ProviderNode } from "../types/node";

export function useNodes(clusterId?: string) {
  const [nodes, setNodes] = useState<ProviderNode[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const seqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const refresh = useCallback(async () => {
    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++seqRef.current;

    setLoading(true);
    setError(null);

    try {
      const token = providerStore.getState().session?.accessToken;
      const items = await nodesService.listNodes(
        clusterId,
        token,
        controller.signal,
      );
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setNodes(items);
      providerStore.markSynced();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error ? err.message : "Unable to load provider GPU nodes.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, [clusterId]);

  useEffect(() => {
    void refresh();
    return () => {
      abortRef.current?.abort();
    };
  }, [refresh]);

  const drain = useCallback(
    async (nodeId: string, request?: NodeDrainRequest) => {
      setError(null);
      try {
        const token = providerStore.getState().session?.accessToken;
        const updated = await nodesService.drainNode(nodeId, request, token);
        setNodes((current) =>
          current.map((node) => (node.id === nodeId ? updated : node)),
        );
        return updated;
      } catch (err) {
        const message =
          err instanceof Error ? err.message : "Failed to drain GPU node.";
        setError(message);
        throw err;
      }
    },
    [],
  );

  const uncordon = useCallback(async (nodeId: string) => {
    setError(null);
    try {
      const token = providerStore.getState().session?.accessToken;
      const updated = await nodesService.uncordonNode(nodeId, token);
      setNodes((current) =>
        current.map((node) => (node.id === nodeId ? updated : node)),
      );
      return updated;
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Failed to uncordon GPU node.";
      setError(message);
      throw err;
    }
  }, []);

  return {
    nodes,
    loading,
    error,
    refresh,
    drain,
    uncordon,
  };
}