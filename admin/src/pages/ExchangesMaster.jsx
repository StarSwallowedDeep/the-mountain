import { useState } from "react";
import { usePagedList } from "../hooks/usePagedList";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";

const STATUS_HELP = {
  "수거중": "회수 시뮬레이션 진행 중",
  "검수대기": "회수 상품 검수 결과를 선택해 주세요",
  "교환상품준비중": "교환 상품 재고 확인 후 출고 예정",
  "교환상품배송중": "교환 상품 배송 시뮬레이션 진행 중",
  "교환완료": "교환 상품 배송 완료",
  "거절": "교환 신청 거절",
};
const FILTERS = ["전체", "수거중", "검수대기", "교환상품준비중", "교환상품배송중", "교환완료", "거절"];

export default function ExchangesMaster() {
  const [error, setError] = useState("");
  const [busyId, setBusyId] = useState(null);
  const [filter, setFilter] = useState("전체");
  const list = usePagedList("admin/exchanges", { path: "/admin/exchanges", extraParams: { status: filter === "전체" ? "" : filter } });
  const { rows, loading } = list;
  const loadRows = list.reload;

  async function updateExchange(row, action, payload = {}) {
    const messages = {
      inspectionNormal: "선택한 교환의 회수 상품을 정상으로 판정할까요? 기존 상품 재고를 복구합니다.",
      inspectionDefect: "선택한 교환의 회수 상품을 불량으로 판정할까요? 기존 상품 재고는 복구하지 않습니다.",
    };
    if (!window.confirm(messages[action])) return;
    let body = payload;
    let path = `/admin/exchanges/${row.exchangeId}`;
    if (action === "inspectionNormal" || action === "inspectionDefect") {
      path += "/inspection";
      body = { condition: action === "inspectionNormal" ? "NORMAL" : "DEFECT" };
    }
    setBusyId(row.exchangeId); setError("");
    try {
      const res = await apiFetch(path, { method: "PUT", body: JSON.stringify(body) });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || "교환 상태 변경에 실패했습니다.");
      await loadRows();
    } catch (e) { setError(e.message || "교환 처리 중 오류가 발생했습니다."); }
    finally { setBusyId(null); }
  }

  const visibleRows = rows;

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div><p className="data-table-page__breadcrumb">주문·결제</p><h2>교환</h2><TableApiInfo table="fact_exchange" api="/api/admin/exchanges" /></div>
        <button className="btn btn--outline btn--small" onClick={loadRows} disabled={loading}>새로고침</button>
      </div>
      <p style={{ fontSize: 13, color: "#666", marginBottom: 16 }}>
교환 신청은 자동으로 수거 단계에 진입합니다. 관리자는 회수된 상품의 검수 결과만 입력하며, 기존 상품 재고와 교환 상품 출고는 검수 결과 및 판매 가능 재고에 따라 시스템이 처리합니다.
      </p>
      <div style={{ display: "flex", gap: 8, marginBottom: 16, flexWrap: "wrap" }}>
        {FILTERS.map((status) => <button key={status} className={`btn btn--small ${filter === status ? "btn--primary" : "btn--outline"}`} onClick={() => setFilter(status)}>{status}</button>)}
      </div>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (상품 ID·사유·상태 등)" />
      {list.error && <p className="form-error" style={{ marginBottom: 12 }}>{list.error}</p>}
      {error && <p className="form-error" style={{ marginBottom: 12 }}>{error}</p>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : visibleRows.length === 0 ? <p className="data-table-page__loading">{list.filtered || filter !== "전체" ? "검색 결과가 없습니다." : "교환 내역이 없습니다."}</p>
        : <div className="data-table-wrap"><table>
          <thead><tr><SortTh columnKey="exchangeId" {...list.sortProps}>교환 ID</SortTh><th>주문번호</th><th>고객</th><SortTh columnKey="sourceProductId" {...list.sortProps}>기존 상품</SortTh><SortTh columnKey="newProductId" {...list.sortProps}>교환 상품</SortTh><SortTh columnKey="qty" {...list.sortProps}>수량</SortTh><SortTh columnKey="claimReasonCd" {...list.sortProps}>사유</SortTh><SortTh columnKey="status" {...list.sortProps}>상태</SortTh><SortTh columnKey="inspectionCondition" {...list.sortProps}>검수</SortTh><th>작업</th></tr></thead>
          <tbody>{visibleRows.map((row) => (
            <tr key={row.exchangeId}>
              <td>{row.exchangeId}</td>
              <td>{row.orderId || "—"}</td>
              <td>{row.customerId || "비회원"}</td>
              <td>{row.sourceProductName || row.sourceProductId}<div style={{ color: "#888", fontSize: 11 }}>{[row.sourceColor, row.sourceSize].filter(Boolean).join(" / ")}</div></td>
              <td>{row.targetProductName || row.newProductId}<div style={{ color: "#888", fontSize: 11 }}>{[row.targetColor, row.targetSize].filter(Boolean).join(" / ")}</div><div style={{ color: "#888", fontSize: 10 }}>{row.newProductId}</div></td>
              <td>{row.qty ?? "—"}</td>
              <td title={row.reason}>{row.claimReasonCd || "—"}<div style={{ color: "#888", fontSize: 11 }}>{row.reason || "—"}</div></td>
              <td><span title={STATUS_HELP[row.status] || ""}>{row.status || "수거중"}</span><div style={{ color: "#888", fontSize: 11 }}>{STATUS_HELP[row.status] || ""}</div></td>
              <td>{row.inspectionCondition === "NORMAL" ? "정상" : row.inspectionCondition === "DEFECT" ? "불량" : "—"}</td>
              <td><div style={{ display: "flex", gap: 4, minWidth: 210, flexWrap: "wrap" }}>
                {row.status === "검수대기" && <>
                  <button className="btn btn--primary btn--small" disabled={busyId === row.exchangeId} onClick={() => updateExchange(row, "inspectionNormal")}>정상 검수</button>
                  <button className="btn btn--outline btn--small" disabled={busyId === row.exchangeId} onClick={() => updateExchange(row, "inspectionDefect")}>불량 판정</button>
                </>}
                {row.status !== "검수대기" ? "—" : null}
              </div></td>
            </tr>
          ))}</tbody>
        </table></div>}
      <ListPager {...list.pagerProps} />
    </div>
  );
}
