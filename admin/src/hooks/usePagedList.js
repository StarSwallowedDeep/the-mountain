import { useCallback, useEffect, useRef, useState } from "react";
import { apiFetch } from "../api/client";

export const PAGE_SIZES = [20, 50, 100];
const DEFAULT_STATE = { resource: null, q: "", from: "", to: "", sort: null, size: PAGE_SIZES[0] };

/**
 * 어드민 목록 공통 훅. 서버에서 한 페이지(기본 20건)만 가져오고, 검색어·기간·정렬·페이지 크기를 모두 서버에 보낸다.
 * - 정렬을 고르지 않으면 서버가 최신 등록순으로 준다.
 * - 리소스(resource)가 바뀌면 검색·정렬 조건은 처음 상태로 돌아간다.
 * - extraParams: 목록 요청에 덧붙일 쿼리(빈 값은 붙지 않는다). 바뀌면 첫 페이지부터 다시 조회한다.
 * - path: 기본은 `/${resource}`. 다른 경로(예: `/foo/list`)가 필요할 때만 지정한다.
 */
export function usePagedList(resource, { extraParams = null, path = null, enabled = true } = {}) {
  const [query, setQuery] = useState(DEFAULT_STATE);
  const [typed, setTyped] = useState({ resource: null, value: "" });
  const [rows, setRows] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [connected, setConnected] = useState(null);
  const [tick, setTick] = useState(0);
  const requestId = useRef(0);

  const current = query.resource === resource ? query : { ...DEFAULT_STATE, resource };
  const searchText = typed.resource === resource ? typed.value : "";
  const { q, from, to, sort, size } = current;
  const extraKey = JSON.stringify(extraParams ?? {});
  const basePath = path ?? `/${resource}`;

  // 검색어는 입력을 멈춘 뒤 0.3초 후에 서버에 보낸다.
  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery((cur) => {
        const base = cur.resource === resource ? cur : { ...DEFAULT_STATE, resource };
        const next = searchText.trim();
        return base.q === next ? base : { ...base, q: next };
      });
    }, 300);
    return () => clearTimeout(timer);
  }, [searchText, resource]);

  const patch = useCallback((changes) => {
    setQuery((cur) => ({ ...(cur.resource === resource ? cur : { ...DEFAULT_STATE, resource }), ...changes }));
  }, [resource]);

  const load = useCallback(async (p) => {
    if (!resource || !enabled) { setLoading(false); return; }
    const id = ++requestId.current;
    setLoading(true);
    setError("");
    const params = new URLSearchParams({ page: p, size });
    if (sort) params.set("sort", `${sort.key},${sort.dir}`);
    if (q) params.set("q", q);
    if (from) params.set("from", from);
    if (to) params.set("to", to);
    Object.entries(extraParams ?? {}).forEach(([k, v]) => { if (v !== "" && v != null) params.set(k, v); });
    try {
      const res = await apiFetch(`${basePath}?${params}`);
      if (id !== requestId.current) return;
      if (!res.ok) {
        const data = await res.json().catch(() => ({}));
        // 정렬할 수 없는 열을 눌렀다면 정렬만 풀고 안내한다.
        if (res.status === 400 && sort) patch({ sort: null });
        setError(data.message || "목록을 불러오지 못했습니다.");
        setConnected(true);
        return;
      }
      const data = await res.json();
      setConnected(true);
      setRows(data.content ?? (Array.isArray(data) ? data : []));
      setTotalPages(data.totalPages || 1);
      setTotal(data.totalElements ?? 0);
      setPage(p);
    } catch {
      if (id === requestId.current) setConnected(false);
    } finally {
      if (id === requestId.current) setLoading(false);
    }
  }, [resource, enabled, basePath, size, sort, q, from, to, extraKey, patch]);

  // 조회 조건이 바뀌면 첫 페이지부터 다시 불러온다.
  useEffect(() => { load(0); }, [load, tick]);

  const toggleSort = useCallback((key) => {
    patch({
      sort: !sort || sort.key !== key ? { key, dir: "asc" } : sort.dir === "asc" ? { key, dir: "desc" } : null,
    });
  }, [sort, patch]);

  const filtered = !!(q || from || to);

  return {
    rows, loading, error, connected, page, totalPages, total, size,
    sort, toggleSort,
    goPage: load,
    reload: () => load(page),
    reloadFirst: () => setTick((t) => t + 1),
    toolbarProps: {
      search: searchText,
      onSearch: (value) => setTyped({ resource, value }),
      from,
      to,
      onFrom: (value) => patch({ from: value }),
      onTo: (value) => patch({ to: value }),
      size,
      onSize: (value) => patch({ size: Number(value) }),
      total,
      filtered,
      onReset: () => { setTyped({ resource, value: "" }); patch({ q: "", from: "", to: "" }); },
    },
    pagerProps: { page, totalPages, loading, onPage: load },
    sortProps: { sort, onSort: toggleSort },
    filtered,
  };
}
