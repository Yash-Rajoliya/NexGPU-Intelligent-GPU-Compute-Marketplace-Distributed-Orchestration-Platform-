import { useEffect, useState } from "react";
import type { ProviderProfile } from "../../providers";
import { Button } from "../common/Button";
import { Input } from "../common/Input";
import { Select } from "../common/Select";
import { Card } from "../common/Card";

interface ProviderSettingsProps {
  provider: ProviderProfile;
  saving?: boolean;
  onSave: (input: { name: string; region: string }) => Promise<void>;
}

const regionOptions = [
  { label: "India Central", value: "india-central" },
  { label: "India South", value: "india-south" },
  { label: "Asia Pacific", value: "asia-pacific" },
  { label: "US East", value: "us-east" },
  { label: "US West", value: "us-west" },
  { label: "Europe West", value: "europe-west" },
];

export function ProviderSettings({
  provider,
  saving = false,
  onSave,
}: ProviderSettingsProps) {
  const [name, setName] = useState(provider.name);
  const [region, setRegion] = useState(provider.region);
  const [error, setError] = useState("");

  useEffect(() => {
    setName(provider.name);
    setRegion(provider.region);
  }, [provider.name, provider.region]);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");

    try {
      await onSave({ name: name.trim(), region });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to save settings.");
    }
  }

  return (
    <Card title="Provider preferences">
      <form className="space-y-4" onSubmit={submit}>
        <Input
          label="Provider display name"
          value={name}
          onChange={(event) => setName(event.target.value)}
          required
          maxLength={120}
        />
        <Select
          label="Preferred region"
          value={region}
          onChange={(event) => setRegion(event.target.value)}
          options={regionOptions}
          required
        />
        <div>
          <p className="mb-1 text-sm text-slate-500">Provider status</p>
          <p className="text-sm font-medium text-slate-900">{provider.status}</p>
        </div>
        {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
        <Button type="submit" loading={saving} disabled={saving || !name.trim() || !region}>
          Save changes
        </Button>
      </form>
    </Card>
  );
}