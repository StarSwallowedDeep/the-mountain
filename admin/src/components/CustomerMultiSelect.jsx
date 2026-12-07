import { useCallback, useEffect, useRef, useState } from "react";
import { apiFetch } from "../api/client";
import { referenceSource } from "../config/masterIdReferences";

const PAGE_SIZE = 20;
const SEARCH_DELAY_MS = 250;

/**
 * 고객 여러 명 선택(검색형 다중 선택). 고객은 개인정보라 이름 없이 ID로만 보여 준다.
 * - campaignId 없음: 고객 목록(GET /api/dim-customer?q=)에서 20건씩 불러온다.
 * - campaignId 있음: 그 캠페인의 타깃 고객만(GET /api/fact-campaign-target/by-campaign) 20건씩 불러온다.
 * 열면 처음 20건, 맨 아래로 스크롤하면 다음 20건, 글자를 입력하면 서버에서 검색한다.
 * 항목을 누르면 선택/해제되고(목록은 열려 있음), 선택한 고객은 칩으로 보인다. value 는 고객 ID 배열.
 * campaignId 가 바뀌면 선택을 비운다.
 */
export default function CustomerMultiSelect({ value, onChange, campaignId, scoped = false, placeholder = "고객 ID를 검색하세요" }) {
  const selected = Array.isArray(value) ? value : [];
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");
  const [items, setItems] = useState([]);
  const [hasMore, setHasMore] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const requestId = useRef(0);
  const pageRef = useRef(0);
  const prevCampaign = useRef(campaignId);

  const blocked = scoped && !campaignId;

  useEffect(() => {
    if (prevCampaign.current !== campaignId) {
      prevCampaign.current = campaignId;
      if (selected.length > 0) onChange([]);
    }
  }, [campaignId]); // eslint-disable-line react-hooks/exhaustive-deps

  const fetchPage = useCallback((q, page) => {
    const id = ++requestId.current;
    setLoading(true);
    setError("");
    const request = scoped
      ? apiFetch(`/fact-campaign-target/by-campaign?campaignId=${encodeURIComponent(campaignId)}&q=${encodeURIComponent(q)}&page=${page}&size=${PAGE_SIZE}`)
          .then(async (res) => {
            const data = await res.json().catch(() => ({}));
            if (!res.ok) throw new Error(data.message || "고객 목록을 불러오지 못했습니다.");
            return { ids: (data.content || []).map((row) => String(row.customerId)), more: page + 1 < (data.totalPages ?? 0) };
          })
      : referenceSource("customerId").load({ q, page, size: PAGE_SIZE, current: "" })
          .then(({ options, hasMore: more }) => ({ ids: options.map((option) => option.value), more }));
    request
      .then(({ ids, more }) => {
        if (id !== requestId.current) return;
        pageRef.current = page;
        const list = ids.filter((customerId) => customerId !== "GUEST");
        setItems((prev) => (page === 0 ? list : [...prev, ...list.filter((customerId) => !prev.includes(customerId))]));
        setHasMore(more);
      })
      .catch((e) => {
        if (id === requestId.current) setError(e.message || "고객 목록을 불러오지 못했습니다.");
      })
      .finally(() => {
        if (id === requestId.current) setLoading(false);
      });
  }, [scoped, campaignId]);

  useEffect(() => {
    if (!open || blocked) return undefined;
    const timer = setTimeout(() => fetchPage(query.trim(), 0), query ? SEARCH_DELAY_MS : 0);
    return () => clearTimeout(timer);
  }, [open, query, blocked, fetchPage]);

  function toggle(customerId) {
    onChange(selected.includes(customerId) ? selected.filter((v) => v !== customerId) : [...selected, customerId]);
  }

  function handleScroll(e) {
    const list = e.currentTarget;
    if (hasMore && !loading && list.scrollTop + list.clientHeight >= list.scrollHeight - 8) {
      fetchPage(query.trim(), pageRef.current + 1);
    }
  }

  return (
    <div className="searchable-select">
      <input
        type="text"
        value={query}
        placeholder={blocked ? "캠페인을 먼저 선택하세요" : placeholder}
        disabled={blocked}
        autoComplete="off"
        onFocus={() => setOpen(true)}
        onChange={(e) => { setQuery(e.target.value); setOpen(true); }}
        onBlur={() => { setOpen(false); setQuery(""); }}
        onKeyDown={(e) => {
          if (e.key === "Escape") { setOpen(false); e.currentTarget.blur(); }
          if (e.key === "Enter") e.preventDefault();
        }}
      />
      {open && !blocked && (
        <ul
          className="searchable-select__list"
          role="listbox"
          onClick={(e) => e.preventDefault()}
          onMouseDown={(e) => e.preventDefault()}
          onScroll={handleScroll}
        >
          {items.map((customerId) => (
            <li
              key={customerId}
              role="option"
              className={`searchable-select__item${selected.includes(customerId) ? " is-selected" : ""}`}
              onMouseDown={(e) => { e.preventDefault(); toggle(customerId); }}
            >
              {selected.includes(customerId) ? "✓ " : ""}{customerId}
            </li>
          ))}
          {error && <li className="searchable-select__empty">{error}</li>}
          {!error && loading && <li className="searchable-select__empty">불러오는 중...</li>}
          {!error && !loading && items.length === 0 && <li className="searchable-select__empty">검색 결과가 없습니다.</li>}
        </ul>
      )}
      <div style={{ display: "flex", flexWrap: "wrap", gap: 4, marginTop: 6 }}>
        {selected.length > 0 && <span style={{ fontSize: 12, color: "var(--stone)", marginRight: 4 }}>선택 {selected.length}명</span>}
        {selected.map((customerId) => (
          <span key={customerId} className="btn btn--outline btn--small" style={{ fontSize: 11, cursor: "default" }}>
            {customerId}
            <button type="button" aria-label={`${customerId} 선택 해제`} style={{ marginLeft: 4, border: "none", background: "none", cursor: "pointer" }} onClick={() => toggle(customerId)}>✕</button>
          </span>
        ))}
      </div>
    </div>
  );
}
