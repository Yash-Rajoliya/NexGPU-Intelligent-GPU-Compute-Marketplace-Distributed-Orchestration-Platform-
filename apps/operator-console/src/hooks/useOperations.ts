import { useCallback, useEffect, useRef, useState } from "react";
import * as opsService from "../services/operations";
import { operatorStore } from "../store/operatorStore";
import type {
  ClusterSummary,
  GpuDeviceSummary,
  MarketPoint,
  NodeSummary,
  PlatformServiceStatus,
  RegionSummary,
} from "../types/operations";

export function useOperations(regionFilter?: string, pollIntervalMs = 0) {
  const [regions, setRegions] = useState<RegionSummary[]>([]);
  const [clusters, setClusters] = useState<ClusterSummary[]>([]);
  const [nodes, setNodes] = useState<NodeSummary[]>([]);
  const [gpus, setGpus] = useState<GpuDeviceSummary[]>([]);
  const [services, setServices] = useState<PlatformServiceStatus[]>([]);
  const [marketPoints, setMarketPoints] = useState<MarketPoint[]>([]);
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
      const token = operatorStore.getState().accessToken;
      const [nextRegions, nextClusters, nextGpus, nextServices, nextMarket] =
        await Promise.all([
          opsService.listRegions(token, controller.signal),
          opsService.listOpsClusters(regionFilter, token, controller.signal),
          opsService.listOpsGpus(regionFilter, token, controller.signal),
          opsService.listPlatformServices(token, controller.signal),
          opsService.getMarketTelemetry(regionFilter, token, controller.signal),
        ]);
      if (seq !== seqRef.current || controller.signal.aborted) return;

      setRegions(nextRegions);
      setClusters(nextClusters);
      setGpus(nextGpus);
      setServices(nextServices);
      setMarketPoints(nextMarket);
      operatorStore.markRefreshed();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error
          ? err.message
          : "Unable to load platform operations telemetry.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, [regionFilter]);

  const loadClusterNodes = useCallback(async (clusterId: string) => {
    const token = operatorStore.getState().accessToken;
    const nextNodes = await opsService.listOpsNodes(clusterId, token);
    setNodes(nextNodes);
    return nextNodes;
  }, []);

  useEffect(() => {
    void refresh();
    return () => {
      abortRef.current?.abort();
    };
  }, [refresh]);

  useEffect(() => {
    if (!pollIntervalMs || pollIntervalMs <= 0) return;
    const timer = window.setInterval(() => {
      void refresh();
    }, pollIntervalMs);
    return () => window.clearInterval(timer);
  }, [pollIntervalMs, refresh]);

  return {
    regions,
    clusters,
    nodes,
    gpus,
    services,
    marketPoints,
    loading,
    error,
    refresh,
    loadClusterNodes,
  };
}