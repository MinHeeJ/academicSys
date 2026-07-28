import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, beforeEach } from "vitest";
import App from "./App";

const navigation = [
  { menuId: "1", menuName: "사용자 관리", url: "/admin/users", sortOrder: 1 },
  {
    menuId: "2",
    menuName: "조직 관리",
    url: "/admin/organizations",
    sortOrder: 2,
  },
  { menuId: "3", menuName: "역할 관리", url: "/admin/roles", sortOrder: 3 },
  {
    menuId: "4",
    menuName: "사용자 역할 관리",
    url: "/admin/user-roles",
    sortOrder: 4,
  },
  {
    menuId: "5",
    menuName: "메뉴 권한 관리",
    url: "/admin/menu-permissions",
    sortOrder: 5,
  },
  {
    menuId: "6",
    menuName: "메뉴 구조 관리",
    url: "/admin/menu-tree",
    sortOrder: 6,
  },
  {
    menuId: "7",
    menuName: "메뉴 정보 관리",
    url: "/admin/menus",
    sortOrder: 7,
  },
  {
    menuId: "8",
    menuName: "코드그룹 관리",
    url: "/admin/code-groups",
    sortOrder: 8,
  },
  {
    menuId: "9",
    menuName: "상세코드 관리",
    url: "/admin/code-groups/STATUS/codes",
    sortOrder: 9,
  },
];

function json(data: unknown, status = 200) {
  return Promise.resolve(
    new Response(JSON.stringify(data), {
      status,
      headers: { "Content-Type": "application/json" },
    }),
  );
}

beforeEach(() => {
  window.history.pushState({}, "", "/login");
  vi.restoreAllMocks();
});

describe("App routes and states", () => {
  it("renders login loading error and success states with relative api calls", async () => {
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockImplementation((input, init) => {
        if (String(input) === "/api/me")
          return json(
            {
              success: false,
              data: null,
              error: { code: "AUTH_REQUIRED", message: "인증 필요" },
            },
            401,
          );
        if (String(input) === "/api/auth/login")
          return json({
            success: true,
            data: {
              loginId: "admin",
              roles: [{ roleCode: "R09", roleName: "시스템관리자" }],
            },
          });
        if (String(input) === "/api/admin/navigation")
          return json({ success: true, data: navigation });
        if (String(input).startsWith("/api/admin/users"))
          return json({
            success: true,
            data: {
              items: [
                { loginId: "admin", name: "시스템관리자", status: "ACTIVE" },
              ],
              page: 0,
              size: 20,
              count: 1,
            },
          });
        return json(
          {
            success: false,
            data: null,
            error: { code: "NOT_FOUND", message: "없음" },
          },
          404,
        );
      });

    render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "로그인" }));
    expect(
      await screen.findByRole("heading", { name: "사용자 관리" }),
    ).toBeInTheDocument();
    await waitFor(() => expect(screen.getByText("정상")).toBeInTheDocument());
    expect(await screen.findByText("운영 업무 흐름")).toBeInTheDocument();
    expect(screen.getByText("1. 조회")).toBeInTheDocument();
    expect(screen.getByText("2. 선택")).toBeInTheDocument();
    expect(screen.getByText("3. 검토")).toBeInTheDocument();
    expect(screen.getByText("4. 저장")).toBeInTheDocument();
    expect(screen.getByText("API 엔드포인트")).toBeInTheDocument();
    expect(screen.getByText("/api/admin/users")).toBeInTheDocument();
    expect(
      screen.getByText(
        "목록에서 행을 선택하면 우측 검토 패널에서 저장 전 내용을 확인할 수 있습니다.",
      ),
    ).toBeInTheDocument();
    expect(
      fetchMock.mock.calls.every(([url]) => String(url).startsWith("/api/")),
    ).toBe(true);
  });

  it("shows permission state when direct route is not in admin navigation", async () => {
    window.history.pushState({}, "", "/admin/roles");
    vi.spyOn(globalThis, "fetch").mockImplementation((input) => {
      if (String(input) === "/api/me")
        return json({
          success: true,
          data: { loginId: "admin", roles: [{ roleCode: "R09" }] },
        });
      if (String(input) === "/api/admin/navigation")
        return json({ success: true, data: [navigation[0]] });
      return json(
        {
          success: false,
          data: null,
          error: { code: "FORBIDDEN", message: "권한 없음" },
        },
        403,
      );
    });

    render(<App />);
    expect(await screen.findByText("권한 없음")).toBeInTheDocument();
  });
});
