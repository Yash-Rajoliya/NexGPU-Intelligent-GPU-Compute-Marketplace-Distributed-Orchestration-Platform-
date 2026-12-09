import { useCallback, useEffect, useRef, useState } from "react";
import * as pricingService from "../services/pricing";
import type {
  ProviderRateRule,
  RateChangeAudit,
} from "../services/pricing";
import { providerStore } from "../store/providerStore";
import {
  PricingForm,
  type PricingFormValues,
} from "../components/pricing/PricingForm";
import { PriceHistory } from "../components/pricing/PriceHistory";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

const FALLBACK_RULES: ProviderRateRule[] = [
  {
    id: "rate-h100-mum",
    gpuModel: "H100-80GB",
    region: "ap-south-1",
    floorPriceUsd: 3.4,
    spotPriceUsd: 4.25,
    autoFloorEnabled: true,
  },
  {
    id: "rate-a100-mum",
    gpuModel: "A100-80GB",
    region: "ap-south-1",
    floorPriceUsd: 2.1,
    spotPriceUsd: 2.75,
    autoFloorEnabled: true,
  },
  {
    id: "rate-l40s-mum",
    gpuModel: "L40S-48GB",
    region: "ap-south-1",
    floorPriceUsd: 1.15,
    spotPriceUsd: 1.5,
    autoFloorEnabled: false,
  },
];

export function PricingPage() {
  const [rules, setRules] = useState<ProviderRateRule[]>(FALLBACK_RULES);
  const [history, setHistory] = useState<RateChangeAudit[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [publishing, setPublishing] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const seqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const loadPricing = useCallback(async () => {
    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++seqRef.current;

    setLoading(true);
    setError(null);

    try {
      const token = providerStore.getState().session?.accessToken;
      const [nextRules, nextHistory] = await Promise.all([
        pricingService.listRateRules(undefined, token, controller.signal),
        pricingService.listPriceHistory(token, controller.signal),
      ]);
      if (seq !== seqRef.current || controller.signal.aborted) return;
      if (nextRules.length) {
        setRules(nextRules);
      }
      setHistory(nextHistory);
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error
          ? err.message
          : "Unable to synchronize pricing rules from the marketplace.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    void loadPricing();
    return () => {
      abortRef.current?.abort();
    };
  }, [loadPricing]);

  const handleSaveRule = async (values: PricingFormValues) => {
    setError(null);
    setStatusMessage(null);

    if (
      !Number.isFinite(values.floorPriceUsd) ||
      values.floorPriceUsd <= 0 ||
      !Number.isFinite(values.spotPriceUsd) ||
      values.spotPriceUsd <= 0
    ) {
      throw new Error("Floor and hourly offer prices must be positive values.");
    }
    if (values.spotPriceUsd < values.floorPriceUsd) {
      throw new Error("Hourly offer price cannot be below the reserve floor.");
    }

    const previousRule = rules.find(
      (r) => r.gpuModel === values.gpuModel && r.region === values.region,
    );
    const token = providerStore.getState().session?.accessToken;
    const saved = await pricingService.upsertRateRule(values, token);

    setRules((prev) => {
      const exists = prev.some(
        (r) =>
          r.id === saved.id ||
          (r.gpuModel === saved.gpuModel && r.region === saved.region),
      );
      if (!exists) return [saved, ...prev];
      return prev.map((r) =>
        r.id === saved.id ||
        (r.gpuModel === saved.gpuModel && r.region === saved.region)
          ? saved
          : r,
      );
    });

    const auditEntry: RateChangeAudit = {
      id: `audit-${Date.now()}`,
      gpuModel: saved.gpuModel,
      region: saved.region,
      previousPriceUsd: previousRule?.spotPriceUsd ?? saved.floorPriceUsd,
      newPriceUsd: saved.spotPriceUsd,
      changedAt: new Date().toISOString(),
      changedBy:
        providerStore.getState().session?.operator.email ?? "provider-operator",
      reason: values.reason,
    };
    setHistory((prev) => [auditEntry, ...prev]);
    setStatusMessage(
      `Saved ${saved.gpuModel} (${saved.region}) at $${saved.spotPriceUsd.toFixed(2)}/hr.`,
    );
  };

  const handlePublishRateCard = async () => {
    setPublishing(true);
    setError(null);
    setStatusMessage(null);

    try {
      for (const rule of rules) {
        if (
          !Number.isFinite(rule.spotPriceUsd) ||
          rule.spotPriceUsd < rule.floorPriceUsd
        ) {
          throw new Error(
            `Invalid rate on ${rule.gpuModel} (${rule.region}): offer price must be >= floor price.`,
          );
        }
      }

      const token = providerStore.getState().session?.accessToken;
      const result = await pricingService.publishRateCard(undefined, token);
      setStatusMessage(
        `Published ${result.count || rules.length} rate rules at ${result.publishedAt}.`,
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to publish rate card.",
      );
    } finally {
      setPublishing(false);
    }
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Marketplace pricing
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Validate reserve floors, configure hourly spot offers, and publish rate cards.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => void loadPricing()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
          <button
            type="button"
            onClick={() => void handlePublishRateCard()}
            disabled={publishing}
            className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-60"
          >
            {publishing ? "Publishing…" : "Publish rate card"}
          </button>
        </div>
      </div>

      {error && (
        <ErrorState message={error} onRetry={() => void loadPricing()} />
      )}

      {statusMessage && (
        <div
          role="status"
          className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          {statusMessage}
        </div>
      )}

      {loading ? (
        <Loading label="Loading marketplace pricing…" rows={3} />
      ) : (
        <>
          <div className="grid gap-4 md:grid-cols-3">
            {rules.map((rule) => (
              <article
                key={rule.id}
                className="space-y-2 rounded-xl border border-slate-200 bg-white p-5"
              >
                <div className="flex items-center justify-between">
                  <div>
                    <h2 className="font-semibold text-slate-900">
                      {rule.gpuModel}
                    </h2>
                    <p className="text-xs text-slate-500">{rule.region}</p>
                  </div>
                  <span className="rounded-full bg-slate-100 px-2.5 py-0.5 font-mono text-xs text-slate-600">
                    Floor ${rule.floorPriceUsd.toFixed(2)}/hr
                  </span>
                </div>
                <p className="text-xl font-semibold tabular-nums text-slate-900">
                  ${rule.spotPriceUsd.toFixed(2)}/hr
                </p>
                <p className="text-xs text-slate-500">
                  Auto-floor guardrail:{" "}
                  <span className="font-medium text-slate-700">
                    {rule.autoFloorEnabled ? "Enabled" : "Disabled"}
                  </span>
                </p>
              </article>
            ))}
          </div>

          <PricingForm onSubmit={handleSaveRule} />
          <PriceHistory entries={history} />
        </>
      )}
    </div>
  );
}