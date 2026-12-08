import { describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import { MarketplacePage } from "../src/app/pages/MarketplacePage";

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

describe("Marketplace page", () => {
  it("renders marketplace content", () => {
    render(<MarketplacePage />);
    expect(
      screen.getByRole("heading", { name: /marketplace/i }),
    ).toBeInTheDocument();
  });
});