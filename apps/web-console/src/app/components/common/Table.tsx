import type { ReactNode } from "react";

export interface TableColumn {
  key: string;
  header: string;
  align?: "left" | "center" | "right";
  className?: string;
}

export interface TableRow {
  id: string;
  [key: string]: ReactNode;
}

interface TableProps {
  columns: TableColumn[];
  rows: TableRow[];
  emptyMessage?: string;
  caption?: string;
}

const alignClass = {
  left: "text-left",
  center: "text-center",
  right: "text-right",
};

export function Table({
  columns,
  rows,
  emptyMessage = "No records found.",
  caption,
}: TableProps) {
  return (
    <div className="w-full overflow-x-auto rounded-lg border border-slate-200">
      <table className="w-full min-w-max border-collapse text-sm">
        {caption && <caption className="sr-only">{caption}</caption>}
        <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
          <tr>
            {columns.map((column) => (
              <th
                key={column.key}
                scope="col"
                className={[
                  "px-4 py-3 font-semibold",
                  alignClass[column.align ?? "left"],
                  column.className ?? "",
                ].join(" ")}
              >
                {column.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100 bg-white">
          {rows.length === 0 ? (
            <tr>
              <td colSpan={columns.length} className="px-4 py-10 text-center text-slate-500">
                {emptyMessage}
              </td>
            </tr>
          ) : (
            rows.map((row) => (
              <tr key={row.id} className="hover:bg-slate-50/70">
                {columns.map((column) => (
                  <td
                    key={column.key}
                    className={[
                      "px-4 py-3 align-middle text-slate-700",
                      alignClass[column.align ?? "left"],
                      column.className ?? "",
                    ].join(" ")}
                  >
                    {row[column.key] ?? "—"}
                  </td>
                ))}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}