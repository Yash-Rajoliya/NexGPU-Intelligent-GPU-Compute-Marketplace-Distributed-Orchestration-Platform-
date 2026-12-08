import { describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import { WorkloadsPage } from "../src/app/pages/WorkloadsPage";

vi.mock("../src/app/providers", () => ({
  useApp: () => ({
    accessToken: "test-token",
    user: {
      id: "user-1",
      tenantId: "tenant-1",
      email: "test@example.com",
      displayName: "Test User",
    },
    setSession: vi.fn(),
    clearSession: vi.fn(),
  }),
}));

describe("Workloads page", () => {
  it("renders the workloads page", () => {
    render(<WorkloadsPage />);
    expect(
      screen.getByRole("heading", { name: /workloads/i }),
    ).toBeInTheDocument();
  });
});