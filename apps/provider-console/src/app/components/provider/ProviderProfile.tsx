import { useEffect, useState } from "react";
import type { ProviderProfile as Provider } from "../../providers";
import { apiRequest } from "../../services/api";
import { Button } from "../common/Button";
import { Input } from "../common/Input";
import { Card } from "../common/Card";

interface ProviderProfileProps {
  provider: Provider;
  onSaved: (provider: Provider) => void;
}

export function ProviderProfile({ provider, onSaved }: ProviderProfileProps) {
  const [name, setName] = useState(provider.name);
  const [region, setRegion] = useState(provider.region);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    setName(provider.name);
    setRegion(provider.region);
  }, [provider.name, provider.region]);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaving(true);
    setError("");

    try {
      const updated = await apiRequest<Provider>("/v1/providers/me", {
        method: "PATCH",
        body: { name: name.trim(), region },
      });
      onSaved(updated);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not update provider profile.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <Card title="Provider information">
      <form className="space-y-4" onSubmit={submit}>
        <Input label="Provider name" value={name} onChange={(e) => setName(e.target.value)} required maxLength={120} />
        <Input label="Primary region" value={region} onChange={(e) => setRegion(e.target.value)} required maxLength={80} />
        <div>
          <p className="mb-1 text-sm text-slate-500">Provider ID</p>
          <code className="break-all text-sm">{provider.id}</code>
        </div>
        {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
        <Button type="submit" loading={saving} disabled={saving || !name.trim() || !region.trim()}>
          Save profile
        </Button>
      </form>
    </Card>
  );
}