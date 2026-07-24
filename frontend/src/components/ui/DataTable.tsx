import { Download } from "lucide-react";

export function DataTable({
  rows,
  loading,
}: {
  rows: Record<string, unknown>[];
  loading: boolean;
}) {
  const keys = rows[0]
    ? Object.keys(rows[0]).slice(0, 5)
    : ["naturalKey", "title", "statusCode", "updatedAt"];

  return (
    <div className="overflow-hidden">
      <div className="mb-2 flex justify-end">
        <button className="inline-flex h-10 items-center gap-2 rounded-full bg-[#f2f3f3] px-4 text-sm font-semibold text-[#333638] transition-colors duration-150 hover:bg-[#f1ecff] hover:text-[#7b5fe2]">
          <Download size={16} />
          Excel
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full border-collapse">
          <thead>
            <tr className="border-b border-[#e9ebec]">
              {keys.map((key) => (
                <th
                  key={key}
                  className="px-4 py-4 text-left text-xs font-bold uppercase tracking-normal text-[#6c7377] md:px-6"
                >
                  {key}
                </th>
              ))}
              <th className="hidden px-6 py-4 text-right text-xs font-bold uppercase text-[#6c7377] md:table-cell">
                Activity
              </th>
            </tr>
          </thead>
          <tbody>
            {loading
              ? Array.from({ length: 5 }).map((_, index) => (
                  <tr key={index} className="border-b border-[#e9ebec]">
                    <td colSpan={keys.length + 1} className="px-4 py-5 md:px-6">
                      <div className="space-y-2">
                        <div className="h-4 w-2/3 animate-pulse rounded bg-[#e9ebec]" />
                        <div className="h-3 w-1/3 animate-pulse rounded bg-[#e9ebec]" />
                      </div>
                    </td>
                  </tr>
                ))
              : rows.map((row, index) => (
                  <tr
                    key={String(row.recordId ?? row.id ?? index)}
                    className="border-b border-[#e9ebec] transition-colors duration-150 ease-in-out hover:bg-[#f1ecff]/50"
                  >
                    {keys.map((key, keyIndex) => (
                      <td
                        key={key}
                        className="min-w-[130px] px-4 py-5 text-sm text-[#333638] md:px-6"
                      >
                        {keyIndex === 0 ? (
                          <div className="flex items-center gap-2">
                            <span className="h-2.5 w-2.5 rounded-sm bg-[#7b5fe2]" />
                            <span className="truncate font-medium">
                              {String(row[key] ?? "-")}
                            </span>
                          </div>
                        ) : key.toLowerCase().includes("status") ? (
                          <span className="inline-flex rounded-full bg-[#f0edfc] px-2 py-1 text-xs font-medium text-[#7b5fe2]">
                            {String(row[key] ?? "-")}
                          </span>
                        ) : (
                          <span className="text-[#6c7377]">
                            {String(row[key] ?? "-")}
                          </span>
                        )}
                      </td>
                    ))}
                    <td className="hidden px-6 py-5 text-right text-sm text-[#6c7377] md:table-cell">
                      방금
                    </td>
                  </tr>
                ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
