import { useState } from "react";
import { Input } from "../components/common/Input";

interface GpuRateRule {
  id: string;
  model: string;
  region: string;
  floorPriceUsd: number;
  spotPriceUsd: number;
  autoBidFloorEnabled: boolean;
}

const INITIAL_RULES: GpuRateRule[] = [
  {
    id: "rate-h100-mum",
    model: "H100-80GB",
    region: "ap-south-1",
    floorPriceUsd: 3.4,
    spotPriceUsd: 4.25,
    autoBidFloorEnabled: true,
  },
  {
    id: "rate-a100-mum",
    model: "A100-80GB",
    region: "ap-south-1",
    floorPriceUsd: 2.1,
    spotPriceUsd: 2.75,
    autoBidFloorEnabled: true,
  },
  {
    id: "rate-l40s-mum",
    model: "L40S-48GB",
    region: "ap-south-1",
    floorPriceUsd: 1.15,
    spotPriceUsd: 1.5,
    autoBidFloorEnabled: false,
  },
];

export function PricingPage() {
  const [rules, setRules] = useState<GpuRateRule[]>(INITIAL_RULES);
  const [savedBanner, setSavedBanner] = useState(false);

  const updateSpotPrice = (id: string, value: string) => {
    const parsed = Number(value);
    if (Number.isNaN(parsed) || parsed < 0) return;
    setSavedBanner(false);
    setRules((prev) =>
      prev.map((rule) =>
        rule.id === id ? { ...rule, spotPriceUsd: parsed } : rule,
      ),
    );
  };

  const toggleAutoFloor = (id: string) => {
    setSavedBanner(false);
    setRules((prev) =>
      prev.map((rule) =>
        rule.id === id
          ? { ...rule, autoBidFloorEnabled: !rule.autoBidFloorEnabled }
          : rule,
      ),
    );
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Marketplace pricing
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Configure hourly spot offers, minimum reserve floors, and auction guardrails per GPU model.
          </p>
        </div>

        <button
          type="button"
          onClick={() => setSavedBanner(true)}
          className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
        >
          Publish rate card
        </button>
      </div>

      {savedBanner && (
        <div
          role="status"
          className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          Updated GPU marketplace rate card staged for offer publisher.
        </div>
      )}

      <div className="grid gap-4 md:grid-cols-3">
        {rules.map((rule) => (
          <article
            key={rule.id}
            className="space-y-4 rounded-xl border border-slate-200 bg-white p-5"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="font-semibold text-slate-900">{rule.model}</h2>
                <p className="text-xs text-slate-500">{rule.region}</p>
              </div>
              <span className="rounded-full bg-slate-100 px-2.5 py-0.5 font-mono text-xs text-slate-600">
                Floor ${rule.floorPriceUsd.toFixed(2)}/hr
              </span>
            </div>

            <Input
              label="Current hourly offer (USD)"
              type="number"
              step="0.05"
              min={rule.floorPriceUsd}
              value={String(rule.spotPriceUsd)}
              onChange={(e) => updateSpotPrice(rule.id, e.target.value)}
            />

            <label className="flex items-center justify-between gap-3 rounded-lg border border-slate-200 p-3 text-xs text-slate-700">
              <span>Enforce floor during spot surges</span>
              <input
                type="checkbox"
                checked={rule.autoBidFloorEnabled}
                onChange={() => toggleAutoFloor(rule.id)}
                className="h-4 w-4 rounded border-slate-300"
              />
            </label>
          </article>
        ))}
      </div>
    </div>
  );
}