import { describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import App from "../src/app/App";

vi.mock("../src/app/providers", async (importOriginal) => {
  const actual = await importOriginal<typeof import("../src/app/providers")>();
  return {
    ...actual,
    AppProviders: ({ children }: { children: React.ReactNode }) => children,
  };
});

describe("Web console application", () => {
  it("renders the application without crashing", () => {
    render(
      <MemoryRouter initialEntries={["/"]}>
        <App />
      </MemoryRouter>,
    );

    expect(document.body.textContent).toBeTruthy();
  });

  it("renders a usable page landmark", () => {
    render(
      <MemoryRouter initialEntries={["/"]}>
        <App />
      </MemoryRouter>,
    );

    expect(
      screen.queryByRole("main") ?? screen.queryByRole("heading"),
    ).toBeTruthy();
  });
});