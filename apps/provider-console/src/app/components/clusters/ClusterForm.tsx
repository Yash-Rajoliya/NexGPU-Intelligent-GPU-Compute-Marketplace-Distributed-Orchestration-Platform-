import { useState } from "react";
import { Button } from "../common/Button";
import { Input } from "../common/Input";
import { Select } from "../common/Select";

interface ClusterFormProps {
  onSubmit: (input: { name: string; region: string }) => Promise<void>;
  onCancel: () => void;
}

const regions = [
  { label: "India Central", value: "india-central" },
  { label: "India South", value: "india-south" },
  { label: "Asia Pacific", value: "asia-pacific" },
  { label: "US East", value: "us-east" },
  { label: "US West", value: "us-west" },
  { label: "Europe West", value: "europe-west" },
];

export function ClusterForm({ onSubmit, onCancel }: ClusterFormProps) {
  const [name, setName] = useState("");
  const [region, setRegion] = useState("");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaving(true);
    setError("");

    try {
      await onSubmit({ name: name.trim(), region });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not register cluster.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="space-y-4" onSubmit={submit}>
      <Input label="Cluster name" value={name} onChange={(e) => setName(e.target.value)} required maxLength={100} />
      <Select label="Region" value={region} onChange={(e) => setRegion(e.target.value)} options={regions} required />
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <div className="flex justify-end gap-2">
        <Button variant="secondary" onClick={onCancel}>Cancel</Button>
        <Button type="submit" loading={saving} disabled={saving || !name.trim() || !region}>Register</Button>
      </div>
    </form>
  );
}