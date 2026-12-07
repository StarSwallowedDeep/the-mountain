/**
 * 정렬할 수 있는 표 머리글 칸. 누를 때마다 오름차순(▲) → 내림차순(▼) → 해제(기본 최신순)로 바뀐다.
 * sort 는 { key, dir } 또는 null, onSort(key) 는 usePagedList 의 sortProps 를 그대로 쓴다.
 * sortable={false} 이면 일반 머리글처럼 그린다(서버가 붙인 이름 열처럼 DB 열이 아닌 것).
 */
export default function SortTh({ columnKey, sort, onSort, sortable = true, style = undefined, children }) {
  if (!sortable || !onSort) return <th style={style}>{children}</th>;
  const active = sort?.key === columnKey;
  const mark = active ? (sort.dir === "asc" ? "▲" : "▼") : "↕";
  return (
    <th
      style={{ cursor: "pointer", userSelect: "none", whiteSpace: "nowrap", ...(style || {}) }}
      onClick={() => onSort(columnKey)}
      aria-sort={active ? (sort.dir === "asc" ? "ascending" : "descending") : "none"}
      title="눌러서 정렬"
    >
      {children}
      <span style={{ marginLeft: 4, fontSize: 10, color: active ? "var(--ink)" : "#B5BBC1" }}>{mark}</span>
    </th>
  );
}
