import { useCallback, useEffect, useState } from "react";
import type { Alert } from "../types/user";
import * as alertsApi from "../services/alerts";

export function useAlerts() {
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setAlerts(await alertsApi.listAlerts());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load alerts.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const acknowledge = useCallback(async (id: string) => {
    const updated = await alertsApi.acknowledgeAlert(id);
    setAlerts((current) => current.map((alert) => alert.id === id ? updated : alert));
    return updated;
  }, []);

  return { alerts, loading, error, refresh, acknowledge };
}