import { useCallback, useEffect, useState } from "react";
import { getProvider, updateProvider } from "../services/provider";
import type { ProviderProfile, UpdateProviderRequest } from "../types/provider";

export function useProvider() {
  const [provider, setProvider] = useState<ProviderProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setProvider(await getProvider());
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load provider");
    } finally {
      setLoading(false);
    }
  }, []);

  const save = useCallback(async (input: UpdateProviderRequest) => {
    const updated = await updateProvider(input);
    setProvider(updated);
    return updated;
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  return { provider, setProvider, loading, error, refresh, save };
}