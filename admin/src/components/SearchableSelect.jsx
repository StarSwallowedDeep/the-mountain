import { useCallback, useEffect, useMemo, useRef, useState } from "react";

const MAX_VISIBLE = 100;
const SERVER_PAGE_SIZE = 20;
const SEARCH_DELAY_MS = 250;

/**
 * 검색형 선택. 저장되는 값은 option.value.
 * - source 없음(정적 모드): options 를 글자로 걸러 고른다. 연월(YearMonthSelect)처럼 정해진 목록 전용이다.
 * - source 있음(서버 모드): 다른 테이블을 가리키는 ID 선택. 열면 처음 20건, 맨 아래로 스크롤하면 다음 20건,
 *   글자를 입력하면 서버에서 검색한다(debounce). 선택된 값의 이름은 source.resolve(id)로 따로 찾는다.
 *   source 는 config/masterIdReferences.js 의 referenceSource(key)로 만든다.
 * 닫혀 있을 때는 선택한 항목의 이름을 보여주고, 선택하지 않은 채 포커스를 잃으면 입력이 비워진다
 * (그래서 required 가 선택 여부를 그대로 검사한다).
 * 현재 값의 이름을 못 찾으면(과거 데이터) 값 그대로 표시해 저장 시 지워지지 않게 한다.
 */
export default function SearchableSelect(props) {
  return props.source ? <ServerSelect {...props} /> : <StaticSelect {...props} />;
}

function StaticSelect({ value, options, onChange, placeholder = "선택하세요", required = false, disabled = false, className = "", style, inputStyle }) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");

  const current = value == null ? "" : String(value);
  const selected = options.find((option) => String(option.value) === current);
  const selectedLabel = current ? (selected ? selected.label : current) : "";

  const filtered = useMemo(() => {
    const keyword = query.trim().toLowerCase();
    const list = keyword
      ? options.filter((option) => option.label.toLowerCase().includes(keyword) || String(option.value).toLowerCase().includes(keyword))
      : options;
    return list;
  }, [options, query]);
  const visible = filtered.slice(0, MAX_VISIBLE);

  function choose(next) {
    onChange(next);
    setOpen(false);
    setQuery("");
  }

  return (
    <div className={className ? `searchable-select ${className}` : "searchable-select"} style={style}>
      <input
        type="text"
        value={open ? query : selectedLabel}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        style={inputStyle}
        autoComplete="off"
        onFocus={() => { setOpen(true); setQuery(""); }}
        onChange={(e) => { setQuery(e.target.value); setOpen(true); }}
        onBlur={() => { setOpen(false); setQuery(""); }}
        onKeyDown={(e) => {
          if (e.key === "Escape") { setOpen(false); e.currentTarget.blur(); }
          if (e.key === "Enter" && open) {
            e.preventDefault();
            if (visible.length > 0) choose(String(visible[0].value));
          }
        }}
      />
      {open && !disabled && (
        <ul className="searchable-select__list" role="listbox" onClick={(e) => e.preventDefault()}>
          {!required && current && (
            <li className="searchable-select__item searchable-select__item--clear" onMouseDown={(e) => { e.preventDefault(); choose(""); }}>
              선택 해제
            </li>
          )}
          {visible.map((option) => (
            <li
              key={option.value}
              role="option"
              className={`searchable-select__item${String(option.value) === current ? " is-selected" : ""}`}
              onMouseDown={(e) => { e.preventDefault(); choose(String(option.value)); }}
            >
              {option.label}
            </li>
          ))}
          {visible.length === 0 && <li className="searchable-select__empty">검색 결과가 없습니다.</li>}
          {filtered.length > MAX_VISIBLE && (
            <li className="searchable-select__empty">{filtered.length - MAX_VISIBLE}건 더 있습니다. 검색어를 입력해 좁혀 주세요.</li>
          )}
        </ul>
      )}
    </div>
  );
}

function ServerSelect({ value, source, onChange, placeholder = "선택하세요", required = false, disabled = false, className = "", style, inputStyle }) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");
  const [items, setItems] = useState([]);
  const [hasMore, setHasMore] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [labels, setLabels] = useState({});
  const requestId = useRef(0);
  const pageRef = useRef(0);

  const current = value == null ? "" : String(value);

  // 선택된 값의 이름: 방금 고른 항목 → 불러온 페이지 → ID 단건 조회 순서로 찾는다.
  const knownLabel = labels[current] ?? items.find((option) => option.value === current)?.label;
  useEffect(() => {
    if (!current || knownLabel) return undefined;
    let alive = true;
    source.resolve(current).then((label) => {
      if (alive && label) setLabels((prev) => ({ ...prev, [current]: label }));
    });
    return () => { alive = false; };
  }, [current, knownLabel, source]);
  const selectedLabel = current ? (knownLabel ?? current) : "";

  const fetchPage = useCallback((q, page) => {
    const id = ++requestId.current;
    setLoading(true);
    setError("");
    source.load({ q, page, size: SERVER_PAGE_SIZE })
      .then(({ options, hasMore: more }) => {
        if (id !== requestId.current) return;
        pageRef.current = page;
        setItems((prev) => (page === 0 ? options : [...prev, ...options.filter((option) => !prev.some((p) => p.value === option.value))]));
        setHasMore(more);
      })
      .catch((e) => {
        if (id === requestId.current) setError(e.message || "목록을 불러오지 못했습니다.");
      })
      .finally(() => {
        if (id === requestId.current) setLoading(false);
      });
  }, [source]);

  // 열릴 때는 바로, 검색어를 바꿀 때는 입력이 멈춘 뒤 첫 페이지부터 다시 받는다.
  useEffect(() => {
    if (!open) return undefined;
    const timer = setTimeout(() => fetchPage(query.trim(), 0), query ? SEARCH_DELAY_MS : 0);
    return () => clearTimeout(timer);
  }, [open, query, fetchPage]);

  function choose(option) {
    if (option) setLabels((prev) => ({ ...prev, [option.value]: option.label }));
    onChange(option ? String(option.value) : "");
    setOpen(false);
    setQuery("");
  }

  function handleScroll(e) {
    const list = e.currentTarget;
    if (hasMore && !loading && list.scrollTop + list.clientHeight >= list.scrollHeight - 8) {
      fetchPage(query.trim(), pageRef.current + 1);
    }
  }

  return (
    <div className={className ? `searchable-select ${className}` : "searchable-select"} style={style}>
      <input
        type="text"
        value={open ? query : selectedLabel}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        style={inputStyle}
        autoComplete="off"
        onFocus={() => { setOpen(true); setQuery(""); }}
        onChange={(e) => { setQuery(e.target.value); setOpen(true); }}
        onBlur={() => { setOpen(false); setQuery(""); }}
        onKeyDown={(e) => {
          if (e.key === "Escape") { setOpen(false); e.currentTarget.blur(); }
          if (e.key === "Enter" && open) {
            e.preventDefault();
            if (items.length > 0) choose(items[0]);
          }
        }}
      />
      {open && !disabled && (
        <ul
          className="searchable-select__list"
          role="listbox"
          onClick={(e) => e.preventDefault()}
          onMouseDown={(e) => e.preventDefault()}
          onScroll={handleScroll}
        >
          {!required && current && (
            <li className="searchable-select__item searchable-select__item--clear" onMouseDown={(e) => { e.preventDefault(); choose(null); }}>
              선택 해제
            </li>
          )}
          {items.map((option) => (
            <li
              key={option.value}
              role="option"
              className={`searchable-select__item${option.value === current ? " is-selected" : ""}`}
              onMouseDown={(e) => { e.preventDefault(); choose(option); }}
            >
              {option.label}
            </li>
          ))}
          {error && <li className="searchable-select__empty">{error}</li>}
          {!error && loading && <li className="searchable-select__empty">불러오는 중...</li>}
          {!error && !loading && items.length === 0 && <li className="searchable-select__empty">검색 결과가 없습니다.</li>}
        </ul>
      )}
    </div>
  );
}
