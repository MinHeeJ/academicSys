import { Database, Save, Trash2 } from "lucide-react";

export function DetailForm({
  title,
  canAccess,
  onSave,
}: {
  title: string;
  canAccess: boolean;
  onSave: () => void;
}) {
  return (
    <div className="mt-4 rounded-2xl border border-[#e9ebec] bg-white p-4 transition-shadow duration-300 ease-in-out hover:shadow-card-hover">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-[#333638]">
            Detail/Form or Tabs
          </h2>
          <p className="mt-1 text-sm leading-5 text-[#6c7377]">
            필수 입력 항목은 *로 표시하고 서버 검증 메시지를 이 영역에
            연결합니다.
          </p>
        </div>
        <span className="inline-flex items-center gap-1 rounded-full bg-[#f0edfc] px-2 py-1 text-xs text-[#7b5fe2]">
          <Database size={14} />
          PostgreSQL/MyBatis
        </span>
      </div>
      <label className="mt-4 block text-sm font-bold text-[#333638]">
        관리명 <span className="text-[#c80001]">*</span>
        <input
          value={title}
          readOnly
          className="mt-2 h-10 w-full rounded-lg border border-[#bfc3c5] bg-white px-3 text-sm transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
        />
      </label>
      <div className="mt-4 flex flex-wrap gap-2">
        <button
          type="button"
          className="rounded-full bg-[#f2f3f3] px-4 py-2 text-sm font-semibold text-[#333638] transition-colors duration-150 hover:bg-[#f1ecff] hover:text-[#7b5fe2]"
        >
          Cancel
        </button>
        <button
          type="button"
          disabled={!canAccess}
          onClick={onSave}
          className="inline-flex items-center gap-2 rounded-full bg-[#7b5fe2] px-4 py-2 text-sm font-semibold text-white transition-colors duration-150 hover:bg-[#5739c5] disabled:bg-[#bfc3c5]"
        >
          <Save size={16} />
          Save CTA
        </button>
        <button
          type="button"
          onClick={() =>
            window.confirm(
              "삭제하시겠습니까? 논리삭제와 감사로그가 기록됩니다.",
            )
          }
          className="inline-flex items-center gap-2 rounded-full bg-[#c80001] px-4 py-2 text-sm font-semibold text-white transition-colors duration-150 hover:bg-[#a40001]"
        >
          <Trash2 size={16} />
          Delete destructive confirm
        </button>
      </div>
    </div>
  );
}
