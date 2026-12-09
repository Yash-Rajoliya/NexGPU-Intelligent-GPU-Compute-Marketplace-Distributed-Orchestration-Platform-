import { describe, expect, it, vi } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import { ClustersPage } from "../src/app/pages/ClustersPage";

vi.mock("../src/app/services/api", () => ({
  apiRequest: vi.fn(async (path: string) => {
    if (path.includes("/clusters")) {
      return [
        {
          id: "cluster-1",
          providerId: "provider-1",
          name: "GPU Cluster Alpha",
          region: "us-east-1",
          status: "ONLINE",
          gpuCount: 8,
          availableGpuCount: 4,
        },
      ];
    }
    return [];
  }),
}));

describe("ClustersPage", () => {
  it("renders the clusters view", async () => {
    render(<ClustersPage />);
    expect(
      await screen.findByRole("heading", { name: /clusters/i }),
    ).toBeTruthy();
  });

  it("shows a returned cluster when the page loads", async () => {
    render(<ClustersPage />);
    await waitFor(() =>
      expect(screen.getByText("GPU Cluster Alpha")).toBeTruthy(),
    );
  });
});