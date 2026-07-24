import { RotateCcw, Search } from "lucide-react";

export function SearchFilterCard({
  query,
  setQuery,
  pageSize,
  setPageSize,
  onSearch,
}: {
  query: string;
  setQuery: (value: string) => void;
  pageSize: number;
  setPageSize: (value: number) => void;
  onSearch: () => void;
}) {
  return (
    <div className="mb-3 flex flex-wrap items-center gap-3 border-t border-[#e9ebec] pt-4">
      <div className="relative min-w-[240px] flex-1">
        <Search className="absolute left-3 top-2.5 text-[#959b9f]" size={18} />
        <input
          aria-label="검색어"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          className="h-10 w-full rounded-full border border-[#bfc3c5] bg-white px-4 pl-10 text-sm transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
          placeholder="조건: 교번, 코드, 명칭"
        />
      </div>
      <select
        aria-label="페이지 크기"
        value={pageSize}
        onChange={(event) => setPageSize(Number(event.target.value))}
        className="h-10 rounded-lg border border-[#bfc3c5] bg-white px-3 text-sm transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
      >
        <option value={20}>20건</option>
        <option value={50}>50건</option>
        <option value={100}>100건</option>
      </select>
      <button
        onClick={onSearch}
        className="inline-flex h-10 items-center rounded-full bg-[#7b5fe2] px-4 text-sm font-semibold text-white transition-colors duration-150 hover:bg-[#5739c5]"
      >
        조회
      </button>
      <button
        onClick={() => setQuery("")}
        className="inline-flex h-10 items-center gap-2 rounded-full bg-[#f2f3f3] px-4 text-sm font-semibold text-[#333638] transition-colors duration-150 hover:bg-[#f1ecff] hover:text-[#7b5fe2]"
      >
        <RotateCcw size={14} />
        초기화
      </button>
    </div>
  );
}
