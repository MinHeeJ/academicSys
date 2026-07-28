import { FormEvent, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  CheckCircle2,
  Database,
  LockKeyhole,
  RefreshCw,
  Save,
  Search,
  SlidersHorizontal,
} from "lucide-react";
import { apiGet, apiSend } from "../api";
import type { AdminItem, ListEnvelope, ViewState } from "../types";
import type { ScreenConfig } from "../catalog";

interface Props {
  screen: ScreenConfig;
  allowed: boolean;
}

function normalize(data: ListEnvelope<AdminItem> | AdminItem[]): AdminItem[] {
  if (Array.isArray(data)) return data;
  return data.items ?? [];
}

function itemKey(item: AdminItem, index: number) {
  return String(
    item.userId ??
      item.organizationCode ??
      item.roleCode ??
      item.menuId ??
      item.groupId ??
      item.codeId ??
      index,
  );
}

function StateBadge({ state }: { state: ViewState }) {
  const styles: Record<ViewState, string> = {
    loading: "border-blue-200 bg-blue-50 text-blue-700",
    empty: "border-slate-200 bg-slate-50 text-slate-700",
    error: "border-red-200 bg-red-50 text-red-700",
    permission: "border-amber-200 bg-amber-50 text-amber-700",
    success: "border-emerald-200 bg-emerald-50 text-emerald-700",
  };
  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-1 text-xs font-medium ${styles[state]}`}
    >
      {state}
    </span>
  );
}

function TableSkeleton({ columns }: { columns: number }) {
  return (
    <tbody>
      {Array.from({ length: 6 }).map((_, row) => (
        <tr key={row} className="border-b">
          {Array.from({ length: columns }).map((__, column) => (
            <td key={column} className="p-3">
              <div className="h-4 animate-pulse rounded bg-muted" />
            </td>
          ))}
        </tr>
      ))}
    </tbody>
  );
}

export function AdminScreen({ screen, allowed }: Props) {
  const [keyword, setKeyword] = useState("");
  const [items, setItems] = useState<AdminItem[]>([]);
  const [selected, setSelected] = useState<AdminItem | null>(null);
  const [state, setState] = useState<ViewState>("loading");
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);
  const fields = useMemo(() => screen.fields, [screen.fields]);

  async function load(options?: { keepMessage?: boolean }) {
    if (!allowed) {
      setState("permission");
      return;
    }
    setState("loading");
    if (!options?.keepMessage) setMessage("");
    try {
      const separator = screen.listPath.includes("?") ? "&" : "?";
      const data = await apiGet<ListEnvelope<AdminItem> | AdminItem[]>(
        `${screen.listPath}${separator}keyword=${encodeURIComponent(keyword)}&page=0&size=20`,
      );
      const rows = normalize(data);
      setItems(rows);
      setSelected((current) => current ?? rows[0] ?? null);
      setState(rows.length ? "success" : "empty");
    } catch (err) {
      const status = (err as Error & { status?: number }).status;
      setState(status === 401 || status === 403 ? "permission" : "error");
      setMessage(err instanceof Error ? err.message : "조회 실패");
    }
  }

  useEffect(() => {
    setSelected(null);
    void load();
  }, [screen.route, allowed]);

  async function save(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setState("loading");
    try {
      if (!selected) {
        throw new Error("저장할 행을 먼저 선택해 주세요.");
      }
      if (screen.route === "/admin/users" && selected.userId) {
        await apiSend(`/api/admin/users/${selected.userId}/status`, "PATCH", {
          status: selected.status === "ACTIVE" ? "INACTIVE" : "ACTIVE",
          reason: "화면 저장",
        });
      } else if (
        screen.route === "/admin/organizations" &&
        selected.organizationCode
      ) {
        await apiSend(
          `/api/admin/organizations/${selected.organizationCode}/relationship`,
          "PUT",
          {
            parentOrganizationCode: selected.parentOrganizationCode ?? null,
            validFrom:
              selected.validFrom ?? new Date().toISOString().slice(0, 10),
            validTo: selected.validTo ?? null,
            reason: "화면 저장",
          },
        );
      } else if (screen.route === "/admin/roles" && selected.roleCode) {
        await apiSend(`/api/admin/roles/${selected.roleCode}`, "PUT", {
          roleName: selected.roleName,
          purpose: selected.purpose,
          assignmentBasis: selected.assignmentBasis,
          dataScopeDefault: selected.dataScopeDefault,
          reason: "화면 저장",
        });
      } else if (
        screen.route === "/admin/user-roles" &&
        selected.userId &&
        selected.roleCode
      ) {
        await apiSend(`/api/admin/users/${selected.userId}/roles`, "PUT", {
          roleCodes: [selected.roleCode],
          assignmentType: selected.assignmentType ?? "MANUAL",
          validTo: selected.validTo ?? null,
          approvedBy: selected.approvedBy ?? null,
          reason: "화면 저장",
        });
      } else if (
        screen.route === "/admin/menu-permissions" &&
        selected.menuId &&
        selected.targetType &&
        selected.targetId
      ) {
        await apiSend("/api/admin/menu-permissions", "PUT", {
          targetType: selected.targetType,
          targetId: selected.targetId,
          menuIds: [selected.menuId],
          reason: "화면 저장",
        });
      } else if (screen.route === "/admin/menu-tree" && selected.menuId) {
        await apiSend(`/api/admin/menus/${selected.menuId}/parent`, "PUT", {
          parentMenuId: selected.parentMenuId ?? null,
          reason: "화면 저장",
        });
      } else if (screen.route === "/admin/menus" && selected.menuId) {
        await apiSend(`/api/admin/menus/${selected.menuId}`, "PUT", {
          parentMenuId: selected.parentMenuId ?? null,
          menuName: selected.menuName,
          screenId: selected.screenId ?? null,
          url: selected.url ?? null,
          icon: selected.icon ?? null,
          businessDomain: selected.businessDomain ?? null,
          description: selected.description ?? null,
          status: selected.status ?? "ACTIVE",
          reason: "화면 저장",
        });
      } else if (screen.route === "/admin/code-groups" && selected.groupId) {
        await apiSend(`/api/admin/code-groups/${selected.groupId}`, "PUT", {
          groupName: selected.groupName,
          description: selected.description ?? null,
          managingDepartment: selected.managingDepartment ?? null,
          status: selected.status ?? "ACTIVE",
          reason: "화면 저장",
        });
      } else if (selected.groupId && selected.codeValue) {
        await apiSend(
          `/api/admin/code-groups/${encodeURIComponent(String(selected.groupId))}/codes/${encodeURIComponent(String(selected.codeValue))}`,
          "PUT",
          {
            codeName: selected.codeName,
            parentCodeId: selected.parentCodeId ?? null,
            sortOrder: selected.sortOrder ?? 0,
            attributes: selected.attributes ?? null,
            status: selected.status ?? "ACTIVE",
            validFrom: selected.validFrom ?? null,
            validTo: selected.validTo ?? null,
            reason: "화면 저장",
          },
        );
      } else {
        throw new Error("선택 행에 저장에 필요한 식별자가 없습니다.");
      }
      setMessage("success: 저장되었습니다.");
      await load({ keepMessage: true });
    } catch (err) {
      setState("error");
      setMessage(err instanceof Error ? err.message : "저장 실패");
    } finally {
      setSaving(false);
    }
  }

  if (state === "permission") {
    return (
      <section className="mx-auto max-w-3xl rounded-xl border bg-card p-8 text-card-foreground shadow-sm">
        <div className="flex items-start gap-4">
          <div className="rounded-full bg-amber-50 p-3 text-amber-600">
            <LockKeyhole className="size-6" aria-hidden="true" />
          </div>
          <div>
            <p className="text-sm font-medium text-muted-foreground">
              permission
            </p>
            <h2 className="mt-1 text-2xl font-bold tracking-tight">
              권한 없음
            </h2>
            <p className="mt-3 text-muted-foreground">
              이 화면에 접근할 수 있는 메뉴 권한이 없습니다. 허용된 메뉴만
              사이드바에 표시됩니다.
            </p>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section className="mx-auto flex w-full max-w-7xl flex-col gap-5">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <div className="mb-2 flex items-center gap-2">
            <StateBadge state={state} />
            <span className="text-xs font-medium text-muted-foreground">
              {screen.canonicalId}
            </span>
          </div>
          <h2 className="text-2xl font-bold tracking-tight md:text-3xl">
            {screen.title} 화면
          </h2>
          <p className="mt-2 max-w-3xl text-sm text-muted-foreground">
            검색조건, 목록 테이블, 상세/편집 폼, 저장/취소,
            loading·empty·error·permission·success 상태를 포함한 시스템 관리
            화면입니다.
          </p>
        </div>
        <button
          onClick={() => void load()}
          className="inline-flex h-9 items-center justify-center gap-2 rounded-md border bg-background px-3 text-sm font-medium shadow-xs transition-all duration-200 hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
        >
          <RefreshCw className="size-4" aria-hidden="true" />
          새로고침
        </button>
      </div>

      <div className="rounded-xl border bg-card p-4 shadow-sm">
        <div className="mb-3 flex items-center gap-2 text-sm font-medium">
          <SlidersHorizontal
            className="size-4 text-muted-foreground"
            aria-hidden="true"
          />
          검색 조건
        </div>
        <div className="flex flex-col gap-3 md:flex-row">
          <label className="relative flex-1">
            <span className="sr-only">검색어</span>
            <Search
              className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground"
              aria-hidden="true"
            />
            <input
              value={keyword}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="code, name, status, updatedAt 검색"
              className="flex h-9 w-full rounded-md border border-input bg-transparent py-1 pl-9 pr-3 text-sm shadow-xs transition-colors placeholder:text-muted-foreground focus-visible:border-ring focus-visible:outline-none focus-visible:ring-[3px] focus-visible:ring-ring/50"
            />
          </label>
          <button
            onClick={() => void load()}
            className="inline-flex h-9 items-center justify-center rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground shadow-xs transition-all duration-200 hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
          >
            조회
          </button>
          <button
            onClick={() => {
              setKeyword("");
              void load();
            }}
            className="inline-flex h-9 items-center justify-center rounded-md border bg-background px-4 text-sm font-medium shadow-xs transition-all duration-200 hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
          >
            초기화
          </button>
        </div>
      </div>

      {state === "error" ? (
        <div
          className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700"
          role="alert"
        >
          <AlertCircle className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
          <div>
            <p className="font-semibold">error</p>
            <p>{message}</p>
          </div>
        </div>
      ) : null}
      {message && state === "success" ? (
        <div className="flex items-start gap-3 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700">
          <CheckCircle2 className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
          <p>{message}</p>
        </div>
      ) : null}

      <div className="grid gap-5 xl:grid-cols-[minmax(0,1.45fr)_minmax(320px,0.85fr)]">
        <div className="overflow-hidden rounded-xl border bg-card shadow-sm">
          <div className="flex items-center justify-between border-b px-4 py-3">
            <div>
              <h3 className="font-semibold leading-none">목록 테이블</h3>
              <p className="mt-1 text-xs text-muted-foreground">
                조회 결과 {items.length.toLocaleString()}건
              </p>
            </div>
            <span className="text-xs text-muted-foreground">상태: {state}</span>
          </div>
          <div className="overflow-auto">
            <table className="w-full min-w-[760px] caption-bottom text-sm">
              <thead className="bg-muted/50 text-muted-foreground">
                <tr className="border-b">
                  {fields.map((field) => (
                    <th
                      key={field}
                      className="h-10 px-3 text-left align-middle font-medium"
                    >
                      {field}
                    </th>
                  ))}
                  <th className="h-10 px-3 text-left align-middle font-medium">
                    action
                  </th>
                </tr>
              </thead>
              {state === "loading" ? (
                <TableSkeleton columns={fields.length + 1} />
              ) : (
                <tbody>
                  {items.map((item, index) => {
                    const selectedRow = selected === item;
                    return (
                      <tr
                        key={itemKey(item, index)}
                        className={`border-b transition-colors duration-200 hover:bg-muted/50 ${selectedRow ? "bg-muted" : ""}`}
                      >
                        {fields.map((field) => (
                          <td
                            key={field}
                            className="max-w-56 truncate p-3 align-middle"
                          >
                            {String(item[field] ?? "-")}
                          </td>
                        ))}
                        <td className="p-3 align-middle">
                          <button
                            onClick={() => setSelected(item)}
                            className="inline-flex h-8 items-center justify-center rounded-md border bg-background px-3 text-xs font-medium shadow-xs transition-all duration-200 hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
                          >
                            선택
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                  {state === "empty" ? (
                    <tr>
                      <td
                        colSpan={fields.length + 1}
                        className="h-32 text-center"
                      >
                        <div className="mx-auto flex max-w-sm flex-col items-center gap-2 px-6 text-muted-foreground">
                          <Database className="size-8" aria-hidden="true" />
                          <p className="font-medium text-foreground">
                            empty: 조회 결과가 없습니다.
                          </p>
                          <p className="text-xs">
                            검색 조건을 유지한 상태로 다시 조회하거나
                            초기화하세요.
                          </p>
                        </div>
                      </td>
                    </tr>
                  ) : null}
                </tbody>
              )}
            </table>
          </div>
        </div>

        <form
          onSubmit={save}
          className="rounded-xl border bg-card p-5 shadow-sm"
        >
          <div className="mb-4">
            <h3 className="font-semibold leading-none">상세 또는 편집 폼</h3>
            <p className="mt-2 text-sm text-muted-foreground">
              선택 행을 확인하고 저장 액션을 실행합니다.
            </p>
          </div>
          <div className="space-y-3">
            {fields.slice(0, 6).map((field) => (
              <label key={field} className="block text-sm font-medium">
                {field}
                <input
                  readOnly
                  value={String(selected?.[field] ?? "")}
                  className="mt-1 flex h-9 w-full rounded-md border border-input bg-muted/50 px-3 py-1 text-sm shadow-xs transition-colors placeholder:text-muted-foreground focus-visible:outline-none"
                />
              </label>
            ))}
          </div>
          <div className="mt-5 flex flex-col gap-3 sm:flex-row">
            <button
              disabled={saving || state === "loading"}
              className="inline-flex h-9 items-center justify-center gap-2 rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground shadow-xs transition-all duration-200 hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring disabled:pointer-events-none disabled:opacity-50"
            >
              <Save className="size-4" aria-hidden="true" />
              {saving ? "저장 중..." : screen.primaryAction}
            </button>
            <button
              type="button"
              onClick={() => setSelected(items[0] ?? null)}
              className="inline-flex h-9 items-center justify-center rounded-md border bg-background px-4 text-sm font-medium shadow-xs transition-all duration-200 hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              취소
            </button>
          </div>
        </form>
      </div>
    </section>
  );
}
