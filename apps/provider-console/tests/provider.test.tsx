import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { ProviderPage } from "../src/app/pages/ProviderPage";

vi.mock("../src/app/services/api", () => ({
  apiRequest: vi.fn(async (path: string, options?: RequestInit) => {
    if (path.endsWith("/metrics")) {
      return {
        clusterCount: 1,
        totalGpus: 8,
        availableGpus: 4,
        allocatedGpus: 4,
        utilizationPercent: 50,
        activeWorkloads: 2,
        revenueToDate: 120,
        currency: "USD",
        updatedAt: "2026-10-01T00:00:00Z",
      };
    }
    if (options?.method === "PATCH") {
      return {
        id: "provider-1",
        name: "Updated Provider",
        region: "us-east-1",
        status: "ACTIVE",
      };
    }
    return {
      id: "provider-1",
      name: "Test Provider",
      region: "us-east-1",
      status: "ACTIVE",
    };
  }),
}));

describe("ProviderPage", () => {
  it("renders provider details", async () => {
    render(<ProviderPage />);
    await waitFor(() =>
      expect(screen.getByText(/Test Provider/i)).toBeTruthy(),
    );
  });

  it("exposes the provider page heading", async () => {
    render(<ProviderPage />);
    expect(
      await screen.findByRole("heading", { name: /provider/i }),
    ).toBeTruthy();
  });
});