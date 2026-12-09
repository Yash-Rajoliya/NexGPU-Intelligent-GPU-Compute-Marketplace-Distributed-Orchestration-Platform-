import { useCallback, useEffect, useRef, useState } from "react";
import * as schedulerService from "../services/scheduler";
import { operatorStore } from "../store/operatorStore";
import type {
  PlacementRecord,
  QueueBucketMetric,
  SchedulerHealthStatus,
  SchedulerStrategy,
} from "../types/scheduler";

export function useScheduler(pollIntervalMs = 0) {
  const [health, setHealth] = useState<SchedulerHealthStatus | null>(null);
  const [queueBuckets, setQueueBuckets] = useState<QueueBucketMetric[]>([]);
  const [placements, setPlacements] = useState<PlacementRecord[]>([]);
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
      const [nextHealth, nextQueue, nextPlacements] = await Promise.all([
        schedulerService.getSchedulerHealth(token, controller.signal),
        schedulerService.listQueueBuckets(token, controller.signal),
        schedulerService.listRecentPlacements(25, token, controller.signal),
      ]);
      if (seq !== seqRef.current || controller.signal.aborted) return;

      setHealth(nextHealth);
      setQueueBuckets(nextQueue);
      setPlacements(nextPlacements);
      operatorStore.markRefreshed();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error
          ? err.message
          : "Unable to load GPU scheduler diagnostics.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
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

  const setStrategy = useCallback(
    async (strategy: SchedulerStrategy, preemptionEnabled: boolean) => {
      setError(null);
      try {
        const token = operatorStore.getState().accessToken;
        const updated = await schedulerService.updateSchedulerStrategy(
          strategy,
          preemptionEnabled,
          token,
        );
        setHealth(updated);
        return updated;
      } catch (err) {
        const msg =
          err instanceof Error
            ? err.message
            : "Failed to update scheduler strategy.";
        setError(msg);
        throw err;
      }
    },
    [],
  );

  const triggerCycle = useCallback(async () => {
    setError(null);
    try {
      const token = operatorStore.getState().accessToken;
      const result = await schedulerService.triggerSchedulerCycle(token);
      await refresh();
      return result;
    } catch (err) {
      const msg =
        err instanceof Error
          ? err.message
          : "Failed to trigger scheduling cycle.";
      setError(msg);
      throw err;
    }
  }, [refresh]);

  return {
    health,
    queueBuckets,
    placements,
    loading,
    error,
    refresh,
    setStrategy,
    triggerCycle,
  };
}