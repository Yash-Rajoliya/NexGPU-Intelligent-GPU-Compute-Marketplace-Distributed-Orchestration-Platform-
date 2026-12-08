import { useState } from "react";
import { apiRequest } from "../services/api";
import { useApp } from "../providers";
import { ProviderSettings } from "../components/settings/ProviderSettings";
import { ErrorState } from "../components/common/ErrorState";

export function SettingsPage() {
  const { provider, setProvider } = useApp();
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState("");

  async function save(input: { name: string; region: string }) {
    setSaving(true);
    setError(null);
    setMessage("");

    try {
      const updated = await apiRequest<typeof provider>("/v1/providers/me", {
        method: "PATCH",
        body: input,
      });
      if (updated) setProvider(updated);
      setMessage("Provider settings saved.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to save settings.");
      throw err;
    } finally {
      setSaving(false);
    }
  }

  if (!provider) {
    return <ErrorState message="Load your provider profile before changing settings." />;
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="page-title">Provider settings</h1>
        <p className="page-description">Manage provider information and preferred region.</p>
      </header>
      {error && <ErrorState message={error} />}
      {message && <p role="status" className="text-sm text-emerald-700">{message}</p>}
      <ProviderSettings provider={provider} saving={saving} onSave={save} />
    </div>
  );
}