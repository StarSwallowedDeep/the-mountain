import { PAGE_SIZES } from "../hooks/usePagedList";
import PlainSelect from "./PlainSelect";

const INPUT_STYLE = {
  padding: "8px 10px",
  fontSize: 13,
  border: "1px solid var(--border)",
  borderRadius: "var(--radius)",
  background: "var(--panel)",
  color: "var(--ink)",
};

/**
 * 목록 화면 공통 조회 줄. 인사 이력·상품 화면의 검색 영역과 같은 모양으로 모든 목록에 쓴다.
 * 검색어, 등록일 기간, (화면별 추가 필터 children), 페이지 크기, 전체 건수를 한 줄에 보여 준다.
 * usePagedList 가 돌려주는 toolbarProps 를 그대로 넘기면 된다.
 */
export default function ListToolbar({
  search, onSearch, from, to, onFrom, onTo, size, onSize, total, filtered, onReset,
  placeholder = "검색어 입력", children = null, hideDates = false,
}) {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 10, flexWrap: "wrap", marginBottom: 16 }}>
      <input
        type="text"
        value={search}
        onChange={(e) => onSearch(e.target.value)}
        placeholder={placeholder}
        aria-label="검색어"
        style={{ ...INPUT_STYLE, width: 260, maxWidth: "100%" }}
      />

      {!hideDates && (
        <span style={{ display: "inline-flex", alignItems: "center", gap: 6, fontSize: 12, color: "var(--stone)" }}>
          등록일
          <input type="date" value={from} max={to || undefined} onChange={(e) => onFrom(e.target.value)} aria-label="등록일 시작" style={INPUT_STYLE} />
          ~
          <input type="date" value={to} min={from || undefined} onChange={(e) => onTo(e.target.value)} aria-label="등록일 종료" style={INPUT_STYLE} />
        </span>
      )}

      {children}

      {filtered && (
        <button type="button" className="btn btn--outline btn--small" onClick={onReset}>조건 초기화</button>
      )}

      <span style={{ marginLeft: "auto", display: "inline-flex", alignItems: "center", gap: 10, fontSize: 12, color: "var(--stone)" }}>
        <span>전체 {Number(total || 0).toLocaleString("ko-KR")}건</span>
        <PlainSelect
          style={{ width: 96 }}
          value={size}
          required
          options={PAGE_SIZES.map((n) => ({ value: n, label: `${n}개씩` }))}
          onChange={onSize}
        />
      </span>
    </div>
  );
}
