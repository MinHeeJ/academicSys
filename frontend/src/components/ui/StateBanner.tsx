import {
  AlertTriangle,
  CheckCircle2,
  Loader2,
  RotateCcw,
  ShieldAlert,
} from "lucide-react";
import { Link } from "react-router-dom";
import type { ApiError, ViewState } from "../../routes";

export function StateBanner({
  state,
  error,
  onReset,
}: {
  state: ViewState;
  error: ApiError | null;
  onReset: () => void;
}) {
  if (state === "loading") {
    return (
      <div className="mb-3 flex items-center gap-3 rounded-lg bg-[#f2f3f3] p-3 text-sm text-[#6c7377]">
        <Loader2 className="animate-spin text-[#7b5fe2]" size={16} />
        데이터를 불러오는 중입니다. 10초 이상 지속되면 진행 상태를 안내합니다.
      </div>
    );
  }
  if (state === "empty") {
    return (
      <div className="mb-3 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[#e9ebec] bg-[#f8f9f9] p-4 text-sm text-[#6c7377]">
        <span>
          조회 결과가 없습니다. 검색 조건을 유지한 채 다시 조정할 수 있습니다.
        </span>
        <button
          onClick={onReset}
          className="inline-flex h-9 items-center gap-2 rounded-full bg-[#f2f3f3] px-3 text-sm font-semibold text-[#333638] transition-colors duration-150 hover:bg-[#f1ecff] hover:text-[#7b5fe2]"
        >
          <RotateCcw size={14} />
          조건 초기화
        </button>
      </div>
    );
  }
  if (state === "permission") {
    return (
      <div className="mb-3 flex flex-wrap items-center justify-between gap-3 rounded-2xl bg-[#fff1f1] p-4 text-sm text-[#c80001]">
        <span>
          <ShieldAlert className="mr-2 inline" size={16} />
          권한 없음: 부여된 역할 또는 메뉴 권한을 확인하세요.
        </span>
        <Link
          to="/admin/dashboard"
          className="rounded-full bg-white px-3 py-2 text-sm font-semibold text-[#c80001] transition-colors hover:bg-[#f1ecff]"
        >
          dashboard 이동
        </Link>
      </div>
    );
  }
  if (state === "error") {
    return (
      <div className="mb-3 rounded-2xl bg-[#fff1f1] p-4 text-sm text-[#c80001]">
        <AlertTriangle className="mr-2 inline" size={16} />
        {error?.message ?? "오류가 발생했습니다."} 요청ID:{" "}
        {error?.requestId ?? "-"}
      </div>
    );
  }
  return (
    <div className="mb-3 rounded-lg bg-[#f0edfc] p-3 text-sm text-[#7b5fe2]">
      <CheckCircle2 className="mr-2 inline" size={16} /> 최신 데이터를 표시하고
      있습니다.
    </div>
  );
}
