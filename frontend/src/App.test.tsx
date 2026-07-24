import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { App } from "./App";

describe("App route contract", () => {
  it("renders Korean login screen on public route", () => {
    window.history.pushState(null, "", "/login");
    render(<App />);
    expect(screen.getByText("공통관리 기준정보 콘솔")).toBeInTheDocument();
  });

  it("renders dashboard route without 404 and uses relative API calls", async () => {
    window.history.pushState(null, "", "/admin/dashboard");
    vi.stubGlobal(
      "fetch",
      vi.fn(
        async () =>
          new Response(
            JSON.stringify({
              success: true,
              data: { status: "UP" },
              error: null,
              requestId: "test",
            }),
            { status: 200, headers: { "Content-Type": "application/json" } },
          ),
      ),
    );
    render(<App />);
    expect(await screen.findByText("관리 대시보드")).toBeInTheDocument();
    expect(
      vi.mocked(fetch).mock.calls[0][0]?.toString().startsWith("/api/health"),
    ).toBe(true);
  });
});
