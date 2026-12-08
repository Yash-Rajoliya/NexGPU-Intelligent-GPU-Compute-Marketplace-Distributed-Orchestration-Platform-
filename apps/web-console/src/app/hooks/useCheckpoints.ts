import { useCallback, useEffect, useState } from "react";
import type { Checkpoint } from "../types/checkpoint";
import * as checkpointApi from "../services/checkpoints";

export function useCheckpoints(workloadId?: string) {
  const [checkpoints, setCheckpoints] = useState<Checkpoint[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setCheckpoints(await checkpointApi.listCheckpoints(workloadId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load checkpoints.");
    } finally {
      setLoading(false);
    }
  }, [workloadId]);

  useEffect(() => { void refresh(); }, [refresh]);

  const create = useCallback(async (id: string) => {
    const checkpoint = await checkpointApi.createCheckpoint(id);
    setCheckpoints((current) => [checkpoint, ...current]);
    return checkpoint;
  }, []);

  return { checkpoints, loading, error, refresh, create };
}