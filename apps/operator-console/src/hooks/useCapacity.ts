import { useCallback, useEffect, useRef, useState } from "react";
import * as capacityService from "../services/capacity";
import type {
  CapacityAllocationPoint,
  CapacityPoolSummary,
} from "../services/capacity";
import { operatorStore } from "../store/operatorStore";

export function useCapacity(regionFilter?: string) {
  const [series, setSeries] = useState<CapacityAllocationPoint[]>([]);
  const [pools, setPools] = useState<CapacityPoolSummary[]>([]);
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
      const [nextSeries, nextPools] = await Promise.all([
        capacityService.getCapacitySeries(regionFilter, token, controller.signal),
        capacityService.listCapacityPools(regionFilter, token, controller.signal),
      ]);
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setSeries(nextSeries);
      setPools(nextPools);
      operatorStore.markRefreshed();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error
          ? err.message
          : "Unable to load global GPU capacity telemetry.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, [regionFilter]);

  useEffect(() => {
    void refresh();
    return () => {
      abortRef.current?.abort();
    };
  }, [refresh]);

  const rebalance = useCallback(
    async (region: string) => {
      setError(null);
      try {
        const token = operatorStore.getState().accessToken;
        const result = await capacityService.rebalanceRegionCapacity(
          region,
          token,
        );
        await refresh();
        return result;
      } catch (err) {
        const msg =
          err instanceof Error
            ? err.message
            : "Failed to rebalance region capacity.";
        setError(msg);
        throw err;
      }
    },
    [refresh],
  );

  return {
    series,
    pools,
    loading,
    error,
    refresh,
    rebalance,
  };
}