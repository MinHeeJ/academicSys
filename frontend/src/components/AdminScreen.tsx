import { FormEvent, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  CheckCircle2,
  Database,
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

type Mode = "view" | "create" | "edit" | "recall" | "role";

interface SearchField {
  key: string;
  label: string;
  type?: "text" | "date" | "select";
  options?: string[];
}

const roleOptions = [
  "R01",
  "R02",
  "R03",
  "R04",
  "R05",
  "R06",
  "R07",
  "R08",
  "R09",
];

function normalize(data: ListEnvelope<AdminItem> | AdminItem[]): AdminItem[] {
  if (Array.isArray(data)) return data;
  return data.items ?? [];
}

function flattenTree(
  items: AdminItem[],
  parentId: string | null = null,
  depth = 0,
): AdminItem[] {
  return items.flatMap((item, index) => {
    const menuId = stringValue(item.menuId) || `${parentId ?? "root"}-${index}`;
    const current = {
      ...item,
      parentId: parentId,
      parentMenuId: item.parentMenuId ?? parentId,
      depth,
      sortOrder: Number(item.sortOrder ?? index + 1),
    };
    return [
      current,
      ...flattenTree(
        Array.isArray(item.children) ? item.children : [],
        menuId,
        depth + 1,
      ),
    ];
  });
}

function itemKey(item: AdminItem, index: number) {
  return String(
    item.userId ??
      item.organizationCode ??
      item.roleCode ??
      item.assignmentId ??
      item.menuId ??
      item.groupId ??
      item.codeId ??
      item.codeValue ??
      index,
  );
}

function stringValue(value: unknown) {
  return value == null ? "" : String(value);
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

function searchFields(route: string): SearchField[] {
  if (route === "/admin/users")
    return [
      { key: "userId", label: "사용자ID" },
      { key: "name", label: "이름" },
      { key: "email", label: "이메일" },
      {
        key: "role",
        label: "역할",
        type: "select",
        options: ["", ...roleOptions],
      },
      {
        key: "status",
        label: "상태",
        type: "select",
        options: ["", "ACTIVE", "INACTIVE", "LOCKED"],
      },
    ];
  if (route === "/admin/menu-tree" || route === "/admin/menus")
    return [
      { key: "menuName", label: "메뉴명" },
      { key: "route", label: "Route" },
      {
        key: "enabled",
        label: "사용여부",
        type: "select",
        options: ["", "true", "false"],
      },
    ];
  if (route === "/admin/code-groups/:groupId/codes")
    return [
      { key: "codeId", label: "코드ID" },
      { key: "codeName", label: "코드명" },
      {
        key: "enabled",
        label: "사용여부",
        type: "select",
        options: ["", "true", "false"],
      },
    ];
  return [
    { key: "keyword", label: "키워드" },
    {
      key: "status",
      label: "상태",
      type: "select",
      options: ["", "ACTIVE", "INACTIVE", "REVOKED"],
    },
    { key: "fromDate", label: "시작일", type: "date" },
    { key: "toDate", label: "종료일", type: "date" },
  ];
}

function encodeQuery(criteria: Record<string, string>) {
  const query = new URLSearchParams();
  Object.entries(criteria).forEach(([key, value]) => {
    if (value.trim()) query.set(key, value.trim());
  });
  query.set("page", "0");
  query.set("size", "20");
  return query.toString();
}

function emptyDraft(fields: string[], screen: ScreenConfig): AdminItem {
  const draft: AdminItem = {};
  fields.forEach((field) => {
    draft[field] = field === "status" ? "ACTIVE" : "";
  });
  if (screen.route === "/admin/code-groups/:groupId/codes") {
    const match = screen.listPath.match(
      /\/api\/admin\/code-groups\/([^/]+)\/codes/,
    );
    draft.groupId = match ? decodeURIComponent(match[1]) : "";
  }
  return draft;
}

export function AdminScreen({ screen }: Props) {
  const fields = useMemo(() => screen.fields, [screen.fields]);
  const criteriaFields = useMemo(
    () => searchFields(screen.route),
    [screen.route],
  );
  const initialCriteria = useMemo(
    () => Object.fromEntries(criteriaFields.map((field) => [field.key, ""])),
    [criteriaFields],
  );
  const [criteria, setCriteria] =
    useState<Record<string, string>>(initialCriteria);
  const [items, setItems] = useState<AdminItem[]>([]);
  const [selected, setSelected] = useState<AdminItem | null>(null);
  const [draft, setDraft] = useState<AdminItem>(emptyDraft(fields, screen));
  const [mode, setMode] = useState<Mode>("view");
  const [state, setState] = useState<ViewState>("loading");
  const [message, setMessage] = useState(
    "permission-bypass: 1차 수정 검증 범위에서 권한 없이 모든 화면과 기능을 사용할 수 있습니다.",
  );
  const [saving, setSaving] = useState(false);
  const [roleCode, setRoleCode] = useState("R02");

  useEffect(() => {
    setCriteria(initialCriteria);
  }, [initialCriteria]);

  async function load(options?: { keepMessage?: boolean }) {
    setState("loading");
    if (!options?.keepMessage)
      setMessage(
        "permission-bypass: 1차 수정 검증 범위에서 권한 없이 모든 화면과 기능을 사용할 수 있습니다.",
      );
    try {
      const data = await apiGet<ListEnvelope<AdminItem> | AdminItem[]>(
        `${screen.listPath}?${encodeQuery(criteria)}`,
      );
      const rows =
        screen.route === "/admin/menu-tree"
          ? flattenTree(normalize(data))
          : normalize(data);
      setItems(rows);
      const nextSelected = rows[0] ?? null;
      setSelected(nextSelected);
      setDraft(nextSelected ? { ...nextSelected } : emptyDraft(fields, screen));
      setMode("view");
      setState(rows.length ? "success" : "empty");
    } catch (err) {
      setState("error");
      setMessage(err instanceof Error ? err.message : "조회 실패");
    }
  }

  useEffect(() => {
    setSelected(null);
    setDraft(emptyDraft(fields, screen));
    void load();
  }, [screen.route, screen.listPath]);

  function startCreate() {
    setMode("create");
    setDraft(emptyDraft(fields, screen));
    setMessage("신규 등록: 빈 editable form에 값을 입력한 뒤 저장하세요.");
    setState("success");
  }

  function startEdit() {
    if (!selected) {
      setState("error");
      setMessage("수정할 행을 먼저 선택해 주세요.");
      return;
    }
    setMode("edit");
    setDraft({ ...selected });
    setMessage("수정: 선택 record 값이 editable form에 로드되었습니다.");
    setState("success");
  }

  function startRecall() {
    if (!selected) {
      setState("error");
      setMessage("회수할 행을 먼저 선택해 주세요.");
      return;
    }
    setMode("recall");
    setDraft({ ...selected });
    setMessage(
      `회수 대상: ${itemKey(selected, 0)}. 저장 flow와 분리된 회수 확인 단계입니다.`,
    );
    setState("success");
  }

  function selectRow(item: AdminItem) {
    setSelected(item);
    if (mode !== "create") setDraft({ ...item });
  }

  function updateDraft(field: string, value: string) {
    setDraft((current) => ({ ...current, [field]: value }));
  }

  function createPath() {
    if (screen.route === "/admin/roles") return "/api/admin/roles";
    if (screen.route === "/admin/user-roles") return "/api/admin/user-roles";
    if (screen.route === "/admin/menus") return "/api/admin/menus";
    if (screen.route === "/admin/code-groups") return "/api/admin/code-groups";
    if (screen.route === "/admin/code-groups/:groupId/codes")
      return screen.listPath;
    return null;
  }

  function updatePath() {
    const source = draft;
    if (screen.route === "/admin/users" && source.userId)
      return `/api/admin/users/${source.userId}/status`;
    if (screen.route === "/admin/organizations" && source.organizationCode)
      return `/api/admin/organizations/${source.organizationCode}/relationship`;
    if (screen.route === "/admin/roles" && source.roleCode)
      return `/api/admin/roles/${source.roleCode}`;
    if (screen.route === "/admin/user-roles" && source.userId)
      return `/api/admin/users/${source.userId}/roles`;
    if (screen.route === "/admin/menu-permissions")
      return "/api/admin/menu-permissions";
    if (screen.route === "/admin/menus" && source.menuId)
      return `/api/admin/menus/${source.menuId}`;
    if (screen.route === "/admin/code-groups" && source.groupId)
      return `/api/admin/code-groups/${source.groupId}`;
    if (
      screen.route === "/admin/code-groups/:groupId/codes" &&
      source.codeValue
    )
      return `${screen.listPath}/${encodeURIComponent(stringValue(source.codeValue))}`;
    return null;
  }

  function payload() {
    const body: Record<string, unknown> = {
      ...draft,
      reason: mode === "recall" ? "화면 회수" : "화면 저장",
    };
    if (screen.route === "/admin/users") {
      body.status =
        stringValue(draft.status) === "ACTIVE" ? "INACTIVE" : "ACTIVE";
    }
    if (screen.route === "/admin/user-roles") {
      body.roleCodes = [draft.roleCode || roleCode];
    }
    if (screen.route === "/admin/menu-permissions") {
      body.menuIds = draft.menuId ? [draft.menuId] : [];
    }
    if (screen.route === "/admin/code-groups/:groupId/codes") {
      const match = screen.listPath.match(
        /\/api\/admin\/code-groups\/([^/]+)\/codes/,
      );
      body.groupId = match ? decodeURIComponent(match[1]) : draft.groupId;
    }
    return body;
  }

  async function save(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setState("loading");
    try {
      if (mode === "recall") {
        if (screen.route === "/admin/user-roles" && draft.assignmentId) {
          await apiSend(
            `/api/admin/user-roles/${draft.assignmentId}`,
            "DELETE",
            { reason: "화면 회수" },
          );
        } else {
          const path = updatePath();
          if (!path) throw new Error("회수 대상 식별자가 없습니다.");
          await apiSend(
            path,
            screen.route === "/admin/users" ? "PATCH" : "PUT",
            { ...payload(), status: "INACTIVE" },
          );
        }
      } else if (mode === "create") {
        const path = createPath();
        if (!path) throw new Error("이 화면은 신규 등록 API가 없습니다.");
        await apiSend(path, "POST", payload());
      } else {
        const path = updatePath();
        if (!path)
          throw new Error("선택 행에 저장에 필요한 식별자가 없습니다.");
        await apiSend(
          path,
          screen.route === "/admin/users" ? "PATCH" : "PUT",
          payload(),
        );
      }
      setMessage(
        `${mode === "recall" ? "회수" : "저장"} success: 처리되었습니다.`,
      );
      await load({ keepMessage: true });
    } catch (err) {
      setState("error");
      setMessage(err instanceof Error ? err.message : "저장 실패");
    } finally {
      setSaving(false);
    }
  }

  async function saveMenuOrder() {
    setSaving(true);
    setState("loading");
    try {
      await apiSend("/api/admin/menus/reorder", "PUT", {
        items: items.map((item, index) => ({
          menuId: item.menuId,
          parentId: item.parentId ?? item.parentMenuId ?? null,
          parentMenuId: item.parentMenuId ?? item.parentId ?? null,
          sortOrder: Number(item.sortOrder ?? index + 1),
        })),
        reason: "메뉴 구조 순서 저장",
      });
      setMessage("메뉴 reorder success: 계층과 순서가 저장되었습니다.");
      await load({ keepMessage: true });
    } catch (err) {
      setState("error");
      setMessage(err instanceof Error ? err.message : "순서 저장 실패");
    } finally {
      setSaving(false);
    }
  }

  async function saveRoleChange(event: FormEvent) {
    event.preventDefault();
    if (!selected?.userId) return;
    setSaving(true);
    setState("loading");
    try {
      await apiSend(`/api/admin/users/${selected.userId}/roles`, "PUT", {
        roleCodes: [roleCode],
        assignmentType: "MANUAL",
        reason: "사용자 관리 역할 변경",
      });
      setMessage("역할 변경 success: 목록과 상세를 갱신했습니다.");
      setMode("view");
      await load({ keepMessage: true });
    } catch (err) {
      setState("error");
      setMessage(err instanceof Error ? err.message : "역할 변경 실패");
    } finally {
      setSaving(false);
    }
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
            검색조건, 목록/tree, 상세/form, 상태 메시지 영역을 분리한 테스트
            가능 관리 화면입니다.
          </p>
        </div>
        <button
          onClick={() => void load()}
          className="inline-flex h-9 items-center justify-center gap-2 rounded-md border bg-background px-3 text-sm font-medium shadow-xs hover:bg-accent"
        >
          <RefreshCw className="size-4" aria-hidden="true" />
          새로고침
        </button>
      </div>

      <div
        data-testid="status-area"
        className={`flex items-start gap-3 rounded-xl border p-4 text-sm ${state === "error" ? "border-red-200 bg-red-50 text-red-700" : "border-amber-200 bg-amber-50 text-amber-800"}`}
        role={state === "error" ? "alert" : "status"}
      >
        {state === "error" ? (
          <AlertCircle className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
        ) : (
          <CheckCircle2 className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
        )}
        <p>{message}</p>
      </div>

      <div className="rounded-xl border bg-card p-4 shadow-sm">
        <div className="mb-3 flex items-center gap-2 text-sm font-medium">
          <SlidersHorizontal
            className="size-4 text-muted-foreground"
            aria-hidden="true"
          />
          검색 조건
        </div>
        <div className="grid gap-3 md:grid-cols-4">
          {criteriaFields.map((field) => (
            <label key={field.key} className="block text-sm font-medium">
              {field.label}
              {field.type === "select" ? (
                <select
                  value={criteria[field.key] ?? ""}
                  onChange={(event) =>
                    setCriteria((current) => ({
                      ...current,
                      [field.key]: event.target.value,
                    }))
                  }
                  className="mt-1 flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-sm"
                >
                  {(field.options ?? []).map((option) => (
                    <option key={option} value={option}>
                      {option || "전체"}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type={field.type ?? "text"}
                  value={criteria[field.key] ?? ""}
                  onChange={(event) =>
                    setCriteria((current) => ({
                      ...current,
                      [field.key]: event.target.value,
                    }))
                  }
                  className="mt-1 flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-sm"
                />
              )}
            </label>
          ))}
          <div className="flex items-end gap-2">
            <button
              onClick={() => void load()}
              className="inline-flex h-9 items-center justify-center gap-2 rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground"
            >
              <Search className="size-4" aria-hidden="true" />
              조회
            </button>
            <button
              onClick={() => {
                setCriteria(initialCriteria);
                void load();
              }}
              className="inline-flex h-9 items-center justify-center rounded-md border bg-background px-4 text-sm font-medium"
            >
              초기화
            </button>
          </div>
        </div>
      </div>

      <div className="grid gap-5 xl:grid-cols-[minmax(0,1.45fr)_minmax(320px,0.85fr)]">
        <div className="overflow-hidden rounded-xl border bg-card shadow-sm">
          <div className="flex items-center justify-between border-b px-4 py-3">
            <div>
              <h3 className="font-semibold leading-none">
                {screen.route === "/admin/menu-tree"
                  ? "계층 tree"
                  : "목록 테이블"}
              </h3>
              <p className="mt-1 text-xs text-muted-foreground">
                조회 결과 {items.length.toLocaleString()}건
              </p>
            </div>
            <div className="flex gap-2">
              <button
                onClick={startCreate}
                className="rounded-md border px-3 py-1 text-xs font-medium"
              >
                신규 등록
              </button>
              <button
                onClick={startEdit}
                className="rounded-md border px-3 py-1 text-xs font-medium"
              >
                수정
              </button>
              <button
                onClick={startRecall}
                className="rounded-md border px-3 py-1 text-xs font-medium"
              >
                회수
              </button>
              {screen.route === "/admin/menu-tree" ? (
                <button
                  onClick={() => void saveMenuOrder()}
                  className="rounded-md bg-primary px-3 py-1 text-xs font-medium text-primary-foreground"
                >
                  순서 저장
                </button>
              ) : null}
              {screen.route === "/admin/users" ? (
                <button
                  onClick={() => setMode("role")}
                  className="rounded-md bg-primary px-3 py-1 text-xs font-medium text-primary-foreground"
                >
                  역할 변경
                </button>
              ) : null}
            </div>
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
              <tbody>
                {items.map((item, index) => (
                  <tr
                    key={itemKey(item, index)}
                    className={`border-b hover:bg-muted/50 ${selected === item ? "bg-muted" : ""}`}
                  >
                    {fields.map((field, fieldIndex) => (
                      <td
                        key={field}
                        className="max-w-56 truncate p-3 align-middle"
                        style={
                          fieldIndex === 0
                            ? {
                                paddingLeft: `${12 + Number(item.depth ?? 0) * 20}px`,
                              }
                            : undefined
                        }
                      >
                        {String(item[field] ?? "-")}
                      </td>
                    ))}
                    <td className="p-3 align-middle">
                      <button
                        onClick={() => selectRow(item)}
                        className="rounded-md border px-3 py-1 text-xs font-medium"
                      >
                        선택
                      </button>
                    </td>
                  </tr>
                ))}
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
            </table>
          </div>
        </div>

        {mode === "role" && screen.route === "/admin/users" ? (
          <form
            aria-label="역할 변경 폼"
            onSubmit={(event) => void saveRoleChange(event)}
            className="rounded-xl border bg-card p-5 shadow-sm"
          >
            <h3 className="font-semibold leading-none">역할 변경</h3>
            <p className="mt-2 text-sm text-muted-foreground">
              대상: {String(selected?.loginId ?? "선택 없음")}
            </p>
            <label className="mt-4 block text-sm font-medium">
              변경 역할
              <select
                value={roleCode}
                onChange={(event) => setRoleCode(event.target.value)}
                className="mt-1 flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-sm"
              >
                {roleOptions.map((role) => (
                  <option key={role} value={role}>
                    {role}
                  </option>
                ))}
              </select>
            </label>
            <button
              disabled={!selected?.userId || saving}
              className="mt-5 inline-flex h-9 items-center justify-center rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground disabled:opacity-50"
            >
              역할 저장
            </button>
          </form>
        ) : (
          <form
            onSubmit={(event) => void save(event)}
            className="rounded-xl border bg-card p-5 shadow-sm"
          >
            <div className="mb-4">
              <h3 className="font-semibold leading-none">상세 또는 편집 폼</h3>
              <p className="mt-2 text-sm text-muted-foreground">
                현재 mode: {mode}. 신규 등록/수정/회수/저장을 분리해 실행합니다.
              </p>
            </div>
            <div className="space-y-3">
              {fields.slice(0, 8).map((field) => (
                <label key={field} className="block text-sm font-medium">
                  {field}
                  <input
                    aria-label={field}
                    value={stringValue(draft[field])}
                    onChange={(event) => updateDraft(field, event.target.value)}
                    className="mt-1 flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-sm"
                  />
                </label>
              ))}
            </div>
            <div className="mt-5 flex flex-col gap-3 sm:flex-row">
              <button
                disabled={saving || state === "loading"}
                className="inline-flex h-9 items-center justify-center gap-2 rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground disabled:opacity-50"
              >
                <Save className="size-4" aria-hidden="true" />
                {saving ? "저장 중..." : "저장"}
              </button>
              <button
                type="button"
                onClick={() => {
                  setMode("view");
                  setDraft(
                    selected ? { ...selected } : emptyDraft(fields, screen),
                  );
                }}
                className="inline-flex h-9 items-center justify-center rounded-md border bg-background px-4 text-sm font-medium"
              >
                취소
              </button>
            </div>
          </form>
        )}
      </div>
    </section>
  );
}
