import {
  cleanup,
  render,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, beforeEach, afterEach } from "vitest";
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

function success(data: unknown) {
  return json({ success: true, data });
}

function list(items: unknown[]) {
  return success({ items, page: 0, size: 20, count: items.length });
}

beforeEach(() => {
  window.history.pushState({}, "", "/login");
  vi.restoreAllMocks();
});

afterEach(() => {
  cleanup();
});

describe("App routes and states", () => {
  it("renders login loading error and success states with relative api calls", async () => {
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockImplementation((input) => {
        if (String(input) === "/api/me") {
          return json(
            {
              success: false,
              data: null,
              error: { code: "AUTH_REQUIRED", message: "인증 필요" },
            },
            401,
          );
        }
        if (String(input) === "/api/auth/login") {
          return success({
            loginId: "admin",
            roles: [{ roleCode: "R09", roleName: "시스템관리자" }],
          });
        }
        if (String(input) === "/api/admin/navigation")
          return success(navigation);
        if (String(input).startsWith("/api/admin/users")) {
          return list([
            {
              userId: "00000000-0000-0000-0000-000000000001",
              loginId: "admin",
              name: "시스템관리자",
              status: "ACTIVE",
              roles: "R09:시스템관리자",
            },
          ]);
        }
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
    expect(await screen.findByText("사용자 관리")).toBeInTheDocument();
    await waitFor(() =>
      expect(screen.getByText("success")).toBeInTheDocument(),
    );
    expect(
      fetchMock.mock.calls.every(([url]) => String(url).startsWith("/api/")),
    ).toBe(true);
  });

  it("bypasses missing navigation permission and exposes editable create edit recall flows", async () => {
    window.history.pushState({}, "", "/admin/roles");
    vi.spyOn(globalThis, "fetch").mockImplementation((input, init) => {
      if (String(input) === "/api/me") {
        return success({
          loginId: "professor",
          roles: [{ roleCode: "R01", roleName: "교원" }],
        });
      }
      if (String(input) === "/api/admin/navigation")
        return success([navigation[0]]);
      if (String(input).startsWith("/api/admin/roles")) {
        if (init?.method === "POST" || init?.method === "PUT")
          return success({ updated: true });
        return list([
          {
            roleCode: "R01",
            roleName: "교원",
            purpose: "본인 업무",
            status: "ACTIVE",
          },
        ]);
      }
      return success([]);
    });

    render(<App />);

    expect(await screen.findByText(/permission-bypass/)).toBeInTheDocument();
    expect(screen.queryByText("권한 없음")).not.toBeInTheDocument();
    await userEvent.click(
      await screen.findByRole("button", { name: "신규 등록" }),
    );
    expect(
      screen.getByRole("textbox", { name: "roleCode" }),
    ).not.toHaveAttribute("readonly");
    expect(screen.getByRole("button", { name: "저장" })).toBeEnabled();
    await userEvent.click(screen.getByRole("button", { name: "수정" }));
    expect(screen.getByDisplayValue("교원")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "회수" }));
    expect(screen.getByText(/회수 대상/)).toBeInTheDocument();
  });

  it("uses route groupId for code detail search and save api paths", async () => {
    window.history.pushState({}, "", "/admin/code-groups/AUTH_TYPE/codes");
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockImplementation((input, init) => {
        if (String(input) === "/api/me")
          return success({ loginId: "guest", roles: [] });
        if (String(input) === "/api/admin/navigation") return success([]);
        if (
          String(input).startsWith("/api/admin/code-groups/AUTH_TYPE/codes")
        ) {
          if (init?.method === "PUT") return success({ updated: true });
          return list([
            {
              groupId: "AUTH_TYPE",
              codeValue: "INTERNAL",
              codeName: "내부계정",
              status: "ACTIVE",
            },
          ]);
        }
        return list([]);
      });

    render(<App />);

    expect(await screen.findByText("내부계정")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "수정" }));
    await userEvent.clear(screen.getByRole("textbox", { name: "codeName" }));
    await userEvent.type(
      screen.getByRole("textbox", { name: "codeName" }),
      "내부계정수정",
    );
    await userEvent.click(screen.getByRole("button", { name: "저장" }));
    await waitFor(() =>
      expect(
        fetchMock.mock.calls.some(
          ([url, init]) =>
            String(url) === "/api/admin/code-groups/AUTH_TYPE/codes/INTERNAL" &&
            init?.method === "PUT",
        ),
      ).toBe(true),
    );
    expect(
      fetchMock.mock.calls.some(([url]) =>
        String(url).includes("/STATUS/codes"),
      ),
    ).toBe(false);
  });

  it("renders menu tree children and sends parent/sortOrder reorder payload", async () => {
    window.history.pushState({}, "", "/admin/menu-tree");
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockImplementation((input, init) => {
        if (String(input) === "/api/me")
          return success({ loginId: "guest", roles: [] });
        if (String(input) === "/api/admin/navigation") return success([]);
        if (String(input).startsWith("/api/admin/menu-tree")) {
          return success([
            {
              menuId: "parent",
              menuName: "시스템 관리",
              sortOrder: 1,
              children: [
                {
                  menuId: "child",
                  parentMenuId: "parent",
                  menuName: "사용자 관리",
                  sortOrder: 1,
                },
              ],
            },
          ]);
        }
        if (
          String(input) === "/api/admin/menus/reorder" &&
          init?.method === "PUT"
        )
          return success({ updated: true });
        return list([]);
      });

    render(<App />);

    expect(await screen.findByText("시스템 관리")).toBeInTheDocument();
    expect(screen.getAllByText("사용자 관리").length).toBeGreaterThan(0);
    await userEvent.click(screen.getByRole("button", { name: "순서 저장" }));
    const reorderCall = fetchMock.mock.calls.find(
      ([url, init]) =>
        String(url) === "/api/admin/menus/reorder" && init?.method === "PUT",
    );
    expect(reorderCall).toBeDefined();
    expect(JSON.parse(String(reorderCall?.[1]?.body))).toEqual({
      items: [
        { menuId: "parent", parentId: null, parentMenuId: null, sortOrder: 1 },
        {
          menuId: "child",
          parentId: "parent",
          parentMenuId: "parent",
          sortOrder: 1,
        },
      ],
      reason: "메뉴 구조 순서 저장",
    });
  });

  it("shows user role change button and sends selected role update", async () => {
    window.history.pushState({}, "", "/admin/users");
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockImplementation((input, init) => {
        if (String(input) === "/api/me")
          return success({ loginId: "guest", roles: [] });
        if (String(input) === "/api/admin/navigation") return success([]);
        if (String(input).startsWith("/api/admin/users")) {
          if (init?.method === "PUT") return success({ updated: true });
          return list([
            {
              userId: "00000000-0000-0000-0000-000000000002",
              loginId: "professor",
              name: "김교원",
              roles: "R01:교원",
              status: "ACTIVE",
            },
          ]);
        }
        return list([]);
      });

    render(<App />);

    expect(await screen.findByText("professor")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "역할 변경" }));
    const form = screen.getByLabelText("역할 변경 폼");
    await userEvent.selectOptions(
      within(form).getByLabelText("변경 역할"),
      "R02",
    );
    await userEvent.click(
      within(form).getByRole("button", { name: "역할 저장" }),
    );
    await waitFor(() =>
      expect(
        fetchMock.mock.calls.some(
          ([url, init]) =>
            String(url) ===
              "/api/admin/users/00000000-0000-0000-0000-000000000002/roles" &&
            init?.method === "PUT",
        ),
      ).toBe(true),
    );
  });
});
