import { useState, type FormEvent } from "react";
import { Input } from "../common/Input";
import { ErrorState } from "../common/ErrorState";
import type { CreateClusterRequest } from "../../services/clusters";

export function ClusterForm({
  onSubmit,
  onCancel,
  submitLabel = "Register cluster",
}: {
  onSubmit: (payload: CreateClusterRequest) => Promise<void> | void;
  onCancel?: () => void;
  submitLabel?: string;
}) {
  const [name, setName] = useState("");
  const [region, setRegion] = useState("ap-south-1");
  const [zone, setZone] = useState("ap-south-1a");
  const [totalNodes, setTotalNodes] = useState("2");
  const [totalGpus, setTotalGpus] = useState("16");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);

    const trimmedName = name.trim();
    if (!trimmedName) {
      setError("Cluster name is required.");
      return;
    }

    const parsedNodes = Number(totalNodes);
    const parsedGpus = Number(totalGpus);

    if (!Number.isInteger(parsedNodes) || parsedNodes < 0) {
      setError("Total nodes must be a non-negative whole number.");
      return;
    }
    if (!Number.isInteger(parsedGpus) || parsedGpus < 0) {
      setError("Total GPUs must be a non-negative whole number.");
      return;
    }

    setSubmitting(true);
    try {
      await onSubmit({
        name: trimmedName,
        region,
        zone: zone.trim() || undefined,
        totalNodes: parsedNodes,
        totalGpus: parsedGpus,
      });
      setName("");
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to register cluster.",
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="space-y-4 rounded-xl border border-slate-200 bg-white p-5"
      noValidate
    >
      <div>
        <h2 className="text-base font-semibold text-slate-900">
          Add provider cluster
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Register a new GPU supply cluster for node heartbeat and capacity reporting.
        </p>
      </div>

      {error && <ErrorState title="Validation error" message={error} />}

      <div className="grid gap-4 sm:grid-cols-3">
        <Input
          label="Cluster name"
          placeholder="mumbai-h100-pod-03"
          value={name}
          onChange={(e) => setName(e.target.value)}
          required
        />

        <div>
          <label
            htmlFor="cluster-region"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            Region
          </label>
          <select
            id="cluster-region"
            value={region}
            onChange={(e) => {
              const nextRegion = e.target.value;
              setRegion(nextRegion);
              setZone(`${nextRegion}a`);
            }}
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:outline-none"
          >
            <option value="ap-south-1">ap-south-1 (Mumbai)</option>
            <option value="us-east-1">us-east-1 (N. Virginia)</option>
            <option value="eu-west-1">eu-west-1 (Ireland)</option>
          </select>
        </div>

        <Input
          label="Availability zone"
          placeholder="ap-south-1a"
          value={zone}
          onChange={(e) => setZone(e.target.value)}
        />
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <Input
          label="Expected GPU nodes"
          type="number"
          min={0}
          step={1}
          value={totalNodes}
          onChange={(e) => setTotalNodes(e.target.value)}
        />
        <Input
          label="Expected GPU count"
          type="number"
          min={0}
          step={1}
          value={totalGpus}
          onChange={(e) => setTotalGpus(e.target.value)}
        />
      </div>

      <div className="flex items-center justify-end gap-2 pt-2">
        {onCancel && (
          <button
            type="button"
            onClick={onCancel}
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Cancel
          </button>
        )}
        <button
          type="submit"
          disabled={submitting}
          className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white transition hover:bg-slate-800 disabled:opacity-60"
        >
          {submitting ? "Saving…" : submitLabel}
        </button>
      </div>
    </form>
  );
}