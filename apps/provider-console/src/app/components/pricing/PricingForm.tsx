import { useState, type FormEvent } from "react";
import { Input } from "../common/Input";
import { ErrorState } from "../common/ErrorState";

export interface PricingFormValues {
  gpuModel: string;
  region: string;
  floorPriceUsd: number;
  spotPriceUsd: number;
  autoFloorEnabled: boolean;
  reason?: string;
}

export function PricingForm({
  initialValues,
  onSubmit,
  submitLabel = "Save rate rule",
}: {
  initialValues?: Partial<PricingFormValues>;
  onSubmit: (values: PricingFormValues) => Promise<void> | void;
  submitLabel?: string;
}) {
  const [gpuModel, setGpuModel] = useState(initialValues?.gpuModel ?? "H100-80GB");
  const [region, setRegion] = useState(initialValues?.region ?? "ap-south-1");
  const [floorPriceUsd, setFloorPriceUsd] = useState(
    String(initialValues?.floorPriceUsd ?? "3.20"),
  );
  const [spotPriceUsd, setSpotPriceUsd] = useState(
    String(initialValues?.spotPriceUsd ?? "4.25"),
  );
  const [autoFloorEnabled, setAutoFloorEnabled] = useState(
    initialValues?.autoFloorEnabled ?? true,
  );
  const [reason, setReason] = useState(initialValues?.reason ?? "");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);

    const floor = Number(floorPriceUsd);
    const spot = Number(spotPriceUsd);

    if (!Number.isFinite(floor) || floor <= 0) {
      setError("Floor price must be a positive number.");
      return;
    }
    if (!Number.isFinite(spot) || spot <= 0) {
      setError("Hourly spot price must be a positive number.");
      return;
    }
    if (spot < floor) {
      setError("Hourly spot price cannot be lower than the configured floor price.");
      return;
    }

    setSubmitting(true);
    try {
      await onSubmit({
        gpuModel,
        region,
        floorPriceUsd: floor,
        spotPriceUsd: spot,
        autoFloorEnabled,
        reason: reason.trim() || undefined,
      });
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to save pricing configuration.",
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
          Configure GPU rate rule
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Set hourly marketplace pricing and minimum reserve guardrails per accelerator class.
        </p>
      </div>

      {error && <ErrorState title="Invalid pricing rule" message={error} />}

      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label
            htmlFor="pricing-gpu-model"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            GPU model
          </label>
          <select
            id="pricing-gpu-model"
            value={gpuModel}
            onChange={(e) => setGpuModel(e.target.value)}
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:outline-none"
          >
            <option value="H100-80GB">H100-80GB</option>
            <option value="A100-80GB">A100-80GB</option>
            <option value="L40S-48GB">L40S-48GB</option>
            <option value="L4-24GB">L4-24GB</option>
          </select>
        </div>

        <div>
          <label
            htmlFor="pricing-region"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            Region
          </label>
          <select
            id="pricing-region"
            value={region}
            onChange={(e) => setRegion(e.target.value)}
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:outline-none"
          >
            <option value="ap-south-1">ap-south-1</option>
            <option value="us-east-1">us-east-1</option>
            <option value="eu-west-1">eu-west-1</option>
          </select>
        </div>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <Input
          label="Reserve floor (USD / hr)"
          type="number"
          step="0.05"
          min="0.01"
          value={floorPriceUsd}
          onChange={(e) => setFloorPriceUsd(e.target.value)}
          required
        />
        <Input
          label="Hourly offer price (USD / hr)"
          type="number"
          step="0.05"
          min="0.01"
          value={spotPriceUsd}
          onChange={(e) => setSpotPriceUsd(e.target.value)}
          required
        />
      </div>

      <Input
        label="Change note"
        placeholder="e.g., Peak cluster demand adjustment"
        value={reason}
        onChange={(e) => setReason(e.target.value)}
      />

      <label className="flex items-center gap-2.5 text-sm text-slate-700">
        <input
          type="checkbox"
          checked={autoFloorEnabled}
          onChange={(e) => setAutoFloorEnabled(e.target.checked)}
          className="h-4 w-4 rounded border-slate-300"
        />
        <span>Automatically reject spot bids below reserve floor</span>
      </label>

      <div className="flex justify-end pt-2">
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