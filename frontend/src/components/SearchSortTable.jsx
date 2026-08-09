import { useMemo, useState } from "react";

/**
 * Generic searchable + sortable table used across the Admin Dashboard.
 *
 * @param {Array<{key:string,label:string,sortable?:boolean}>} columns
 * @param {Array<object>} rows
 * @param {(row:object) => JSX.Element} renderRow - renders a <tr> for a row
 * @param {Array<string>} searchKeys - object keys checked against the search box
 * @param {string} [searchPlaceholder]
 */
export default function SearchSortTable({ columns, rows, renderRow, searchKeys, searchPlaceholder = "Search…" }) {
  const [query, setQuery] = useState("");
  const [sortKey, setSortKey] = useState(null);
  const [sortDir, setSortDir] = useState("asc");

  const filtered = useMemo(() => {
    if (!query.trim()) return rows;
    const q = query.toLowerCase();
    return rows.filter((row) =>
      searchKeys.some((key) => String(row[key] ?? "").toLowerCase().includes(q))
    );
  }, [rows, query, searchKeys]);

  const sorted = useMemo(() => {
    if (!sortKey) return filtered;
    const copy = [...filtered];
    copy.sort((a, b) => {
      const av = a[sortKey];
      const bv = b[sortKey];
      if (av == null) return 1;
      if (bv == null) return -1;
      let cmp;
      if (typeof av === "number" && typeof bv === "number") {
        cmp = av - bv;
      } else {
        cmp = String(av).localeCompare(String(bv));
      }
      return sortDir === "asc" ? cmp : -cmp;
    });
    return copy;
  }, [filtered, sortKey, sortDir]);

  const handleSort = (key, sortable) => {
    if (sortable === false) return;
    if (sortKey === key) {
      setSortDir((d) => (d === "asc" ? "desc" : "asc"));
    } else {
      setSortKey(key);
      setSortDir("asc");
    }
  };

  return (
    <div>
      <input
        placeholder={searchPlaceholder}
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        style={{ maxWidth: 280, marginBottom: 14 }}
      />
      <table>
        <thead>
          <tr>
            {columns.map((col) => (
              <th
                key={col.key}
                onClick={() => handleSort(col.key, col.sortable)}
                style={{ cursor: col.sortable === false ? "default" : "pointer", userSelect: "none" }}
              >
                {col.label}
                {sortKey === col.key ? (sortDir === "asc" ? " ▲" : " ▼") : ""}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {sorted.map((row) => renderRow(row))}
        </tbody>
      </table>
      {sorted.length === 0 && <div className="empty-state">No matching records.</div>}
    </div>
  );
}
