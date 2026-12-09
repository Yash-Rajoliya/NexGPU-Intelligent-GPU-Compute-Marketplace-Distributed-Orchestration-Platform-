import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { PricingForm, type PricingFormValues } from "./PricingForm";
import { PriceHistory, type PriceHistoryEntry } from "./PriceHistory";
import { PricingPage } from "../../pages/PricingPage";
import * as pricingService from "../../services/pricing";
import { providerStore } from "../../store/providerStore";

describe("PricingForm", () => {
  afterEach(() => {
    cleanup();
    vi.clearAllMocks();
  });

  it("renders default values and submits valid pricing configuration", async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined);

    render(
      <PricingForm
        initialValues={{
          gpuModel: "H100-80GB",
          region: "ap-south-1",
          floorPriceUsd: 3.2,
          spotPriceUsd: 4.5,
          autoFloorEnabled: true,
          reason: "Initial spot launch",
        }}
        onSubmit={onSubmit}
      />,
    );

    const spotInput = screen.getByLabelText(/hourly offer price/i) as HTMLInputElement;
    fireEvent.change(spotInput, { target: { value: "5.00" } });

    fireEvent.click(screen.getByRole("button", { name: /save rate rule/i }));

    await waitFor(() => {
      expect(onSubmit).toHaveBeenCalledTimes(1);
    });

    const expected: PricingFormValues = {
      gpuModel: "H100-80GB",
      region: "ap-south-1",
      floorPriceUsd: 3.2,
      spotPriceUsd: 5,
      autoFloorEnabled: true,
      reason: "Initial spot launch",
    };
    expect(onSubmit).toHaveBeenCalledWith(expected);
  });

  it("rejects offer price below reserve floor", async () => {
    const onSubmit = vi.fn();

    render(
      <PricingForm
        initialValues={{
          gpuModel: "A100-80GB",
          region: "ap-south-1",
          floorPriceUsd: 2.5,
          spotPriceUsd: 2.8,
        }}
        onSubmit={onSubmit}
      />,
    );

    const spotInput = screen.getByLabelText(/hourly offer price/i);
    fireEvent.change(spotInput, { target: { value: "2.00" } });
    fireEvent.click(screen.getByRole("button", { name: /save rate rule/i }));

    expect(
      await screen.findByText(/cannot be lower than the configured floor price/i),
    ).toBeTruthy();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it("displays an error when onSubmit throws", async () => {
    const onSubmit = vi.fn().mockRejectedValue(new Error("Backend rejected rate"));

    render(<PricingForm onSubmit={onSubmit} />);

    fireEvent.click(screen.getByRole("button", { name: /save rate rule/i }));

    expect(await screen.findByText(/backend rejected rate/i)).toBeTruthy();
  });
});

describe("PriceHistory", () => {
  afterEach(() => {
    cleanup();
  });

  it("renders empty state when there are no price history entries", () => {
    render(<PriceHistory entries={[]} />);
    expect(screen.getByText(/no rate changes recorded yet/i)).toBeTruthy();
  });

  it("renders rate changes with calculated delta and percentage", () => {
    const entries: PriceHistoryEntry[] = [
      {
        id: "hist-1",
        gpuModel: "H100-80GB",
        region: "ap-south-1",
        previousPriceUsd: 4.0,
        newPriceUsd: 4.5,
        changedAt: "2026-12-10T00:00:00.000Z",
        changedBy: "ops@dgcm.local",
        reason: "Peak demand",
      },
      {
        id: "hist-2",
        gpuModel: "L40S-48GB",
        region: "ap-south-1",
        previousPriceUsd: 2.0,
        newPriceUsd: 1.5,
        changedAt: "2026-12-09T12:00:00.000Z",
        changedBy: "ops@dgcm.local",
      },
    ];

    render(<PriceHistory entries={entries} />);

    expect(screen.getByText("H100-80GB")).toBeTruthy();
    expect(screen.getByText("+$0.50 (+12.5%)")).toBeTruthy();
    expect(screen.getByText("Peak demand")).toBeTruthy();

    expect(screen.getByText("L40S-48GB")).toBeTruthy();
    expect(screen.getByText("-$0.50 (-25.0%)")).toBeTruthy();
  });
});

describe("PricingPage", () => {
  beforeEach(() => {
    providerStore.setSession({
      accessToken: "test-provider-token",
      operator: {
        id: "op-1",
        email: "operator@provider.io",
        providerId: "prov-1",
      },
    });
  });

  afterEach(() => {
    cleanup();
    providerStore.clearSession();
    vi.restoreAllMocks();
  });

  it("loads rate rules and history, saves a new rate rule, and publishes rate card", async () => {
    vi.spyOn(pricingService, "listRateRules").mockResolvedValue([
      {
        id: "rule-h100",
        gpuModel: "H100-80GB",
        region: "ap-south-1",
        floorPriceUsd: 3.0,
        spotPriceUsd: 4.0,
        autoFloorEnabled: true,
      },
    ]);
    vi.spyOn(pricingService, "listPriceHistory").mockResolvedValue([]);
    const upsertSpy = vi.spyOn(pricingService, "upsertRateRule").mockResolvedValue({
      id: "rule-h100",
      gpuModel: "H100-80GB",
      region: "ap-south-1",
      floorPriceUsd: 3.2,
      spotPriceUsd: 4.5,
      autoFloorEnabled: true,
    });
    const publishSpy = vi.spyOn(pricingService, "publishRateCard").mockResolvedValue({
      publishedAt: "2026-12-10T01:00:00.000Z",
      count: 1,
    });

    render(<PricingPage />);

    expect(await screen.findByText("$4.00/hr")).toBeTruthy();

    fireEvent.change(screen.getByLabelText(/reserve floor/i), {
      target: { value: "3.20" },
    });
    fireEvent.change(screen.getByLabelText(/hourly offer price/i), {
      target: { value: "4.50" },
    });
    fireEvent.click(screen.getByRole("button", { name: /save rate rule/i }));

    await waitFor(() => {
      expect(upsertSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          gpuModel: "H100-80GB",
          region: "ap-south-1",
          floorPriceUsd: 3.2,
          spotPriceUsd: 4.5,
        }),
        "test-provider-token",
      );
    });

    expect(
      await screen.findByText(/saved h100-80gb \(ap-south-1\) at \$4\.50\/hr/i),
    ).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: /publish rate card/i }));

    await waitFor(() => {
      expect(publishSpy).toHaveBeenCalledWith(undefined, "test-provider-token");
    });

    expect(
      await screen.findByText(/published 1 rate rules/i),
    ).toBeTruthy();
  });

  it("renders error state when loading pricing data fails", async () => {
    vi.spyOn(pricingService, "listRateRules").mockRejectedValue(
      new Error("Pricing service unavailable"),
    );
    vi.spyOn(pricingService, "listPriceHistory").mockRejectedValue(
      new Error("Pricing service unavailable"),
    );

    render(<PricingPage />);

    expect(
      await screen.findByText(/pricing service unavailable/i),
    ).toBeTruthy();
  });
});