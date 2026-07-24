import { Save } from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import { DataTable } from "../components/ui/DataTable";
import { DetailForm } from "../components/ui/DetailForm";
import { SearchFilterCard } from "../components/ui/SearchFilterCard";
import { StateBanner } from "../components/ui/StateBanner";
import type {
  ApiError,
  ApiResponse,
  PageData,
  RouteConfig,
  ViewState,
} from "../routes";

function isPageData(
  value: PageData | Record<string, unknown>,
): value is PageData {
  return Array.isArray((value as PageData).content);
}

export function ManagementPage({
  route,
  role,
}: {
  route: RouteConfig;
  role: string;
}) {
  const params = useParams();
  const [query, setQuery] = useState("");
  const [state, setState] = useState<ViewState>("loading");
  const [data, setData] = useState<Record<string, unknown>[]>([]);
  const [error, setError] = useState<ApiError | null>(null);
  const [toast, setToast] = useState("");
  const [pageSize, setPageSize] = useState(20);
  const canAccess = route.roles.includes(role);
  const apiPath = useMemo(
    () => route.api.replace(":groupId", params.groupId ?? "ACHIEVEMENT_STATUS"),
    [params.groupId, route.api],
  );

  async function load() {
    if (!canAccess) {
      setState("permission");
      setData([]);
      return;
    }
    setState("loading");
    setError(null);
    try {
      const url = apiPath.includes("?")
        ? apiPath
        : `${apiPath}?size=${pageSize}&filter=${encodeURIComponent(query)}`;
      const response = await fetch(url, { headers: { "X-User-Role": role } });
      const json = (await response.json()) as ApiResponse<
        PageData | Record<string, unknown>
      >;
      if (!response.ok || !json.success) {
        setError(json.error);
        setState(response.status === 403 ? "permission" : "error");
        return;
      }
      if (isPageData(json.data)) {
        setData(json.data.content);
        setState(json.data.content.length === 0 ? "empty" : "success");
      } else {
        setData([json.data]);
        setState("success");
      }
    } catch {
      setError({
        code: "NETWORK_ERROR",
        message: "API 연결을 확인하세요.",
        requestId: "-",
      });
      setState("error");
    }
  }

  async function save() {
    const ok = window.confirm("저장하시겠습니까? 변경 이력이 기록됩니다.");
    if (!ok) return;
    const response = await fetch(apiPath, {
      method: route.method === "GET" ? "PUT" : route.method,
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": role,
        "X-User-Id": "admin",
      },
      body: JSON.stringify({
        naturalKey: `${route.title}-${Date.now()}`,
        title: route.title,
        statusCode: "DRAFT",
      }),
    });
    const json = (await response.json()) as ApiResponse<
      Record<string, unknown>
    >;
    if (json.success) {
      setToast("저장되었습니다. 최신 데이터로 재조회했습니다.");
      await load();
    } else {
      setError(json.error);
      setState("error");
    }
  }

  function resetSearch() {
    setQuery("");
    void load();
  }

  useEffect(() => {
    void load();
  }, [route.path, role, pageSize, apiPath]);

  return (
    <div className="flex flex-col gap-4">
      <div className="rounded-t-2xl bg-white p-4 pb-0 shadow-card">
        <div className="mb-3 flex flex-wrap items-stretch gap-3">
          <div className="mr-auto min-w-0">
            <p className="flex items-center gap-2 text-xs font-bold text-[#7b5fe2]">
              <span
                className="h-2.5 w-2.5 rounded-sm"
                style={{ backgroundColor: route.categoryColor }}
              />
              Breadcrumb / {route.group}
            </p>
            <h1 className="mt-1 text-2xl font-black leading-tight text-[#333638]">
              {route.title}
            </h1>
            <p className="mt-1 max-w-2xl text-sm leading-5 text-[#6c7377]">
              {route.description}
            </p>
          </div>
          <button
            onClick={save}
            disabled={!canAccess || state === "loading"}
            className="inline-flex h-10 items-center gap-2 rounded-full bg-[#7b5fe2] px-4 text-sm font-semibold text-white transition-colors duration-150 hover:bg-[#5739c5] disabled:bg-[#bfc3c5]"
          >
            <Save size={16} />
            New/Save
          </button>
        </div>
        <SearchFilterCard
          query={query}
          setQuery={setQuery}
          pageSize={pageSize}
          setPageSize={setPageSize}
          onSearch={load}
        />
      </div>
      <div className="rounded-b-2xl bg-white p-4 pt-0 shadow-card">
        <StateBanner state={state} error={error} onReset={resetSearch} />
        <DataTable rows={data} loading={state === "loading"} />
        <DetailForm title={route.title} canAccess={canAccess} onSave={save} />
        {toast && (
          <p className="mt-3 rounded-lg bg-[#f0fff0] p-3 text-sm text-[#009900]">
            {toast}
          </p>
        )}
      </div>
    </div>
  );
}
