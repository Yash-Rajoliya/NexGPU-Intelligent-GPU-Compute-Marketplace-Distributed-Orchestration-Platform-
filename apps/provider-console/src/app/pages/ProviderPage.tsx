import { useEffect, useState } from "react";
import { useApp } from "../providers";
import type { ProviderProfile as Provider } from "../providers";
import { apiRequest } from "../services/api";
import { ProviderProfile } from "../components/provider/ProviderProfile";
import { ProviderStatus } from "../components/provider/ProviderStatus";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";

export function ProviderPage() {
  const { provider, setProvider } = useApp();
  const [loading, setLoading] = useState(!provider);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (provider) return;

    const controller = new AbortController();

    apiRequest<Provider>("/v1/providers/me", { signal: controller.signal })
      .then(setProvider)
      .catch((err: unknown) => {
        if (!controller.signal.aborted) {
          setError(err instanceof Error ? err.message : "Unable to load provider profile.");
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, [provider, setProvider]);

  if (loading) return <LoadingState label="Loading provider profile…" />;
  if (error) return <ErrorState message={error} />;
  if (!provider) return <ErrorState message="Provider profile is unavailable." />;

  return (
    <div className="space-y-6">
      <header>
        <h1 className="page-title">Provider profile</h1>
        <p className="page-description">Manage your provider identity and marketplace status.</p>
      </header>
      <ProviderStatus status={provider.status} />
      <ProviderProfile provider={provider} onSaved={setProvider} />
    </div>
  );
}