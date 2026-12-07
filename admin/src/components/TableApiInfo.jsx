import { NAV } from "../config/navigation";

const TABLE_OF_RESOURCE = Object.fromEntries(
  NAV.flatMap((group) => group.items)
    .filter((item) => item.resource && item.table)
    .map((item) => [item.resource, item.table])
);

const list = (value) => (Array.isArray(value) ? value : value ? [value] : []);

/**
 * 화면 제목 아래의 "테이블: xxx · API: /api/xxx" 표기. 모든 화면이 이 컴포넌트를 쓴다.
 * resource만 주면 메뉴(NAV)에서 테이블을 찾고, 한 화면이 여러 테이블·API를 쓰면 table/api에 목록을 넘긴다.
 */
export default function TableApiInfo({ resource, table, api, note }) {
  const tables = list(table ?? (resource && TABLE_OF_RESOURCE[resource]));
  const apis = list(api ?? (resource && `/api/${resource}`));
  if (tables.length === 0 && apis.length === 0) return null;
  return (
    <p className="data-table-page__table-name">
      테이블: {tables.join(", ")} · API: {apis.join(", ")}
      {note && ` · ${note}`}
    </p>
  );
}
