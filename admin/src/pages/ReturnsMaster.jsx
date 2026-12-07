import { useState } from "react";
import { usePagedList } from "../hooks/usePagedList";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";

const STATUS_HELP = {
  "접수": "수거 대기",
  "수거중": "수거 시뮬레이션 진행 중",
  "검수대기": "검수 결과를 선택해 주세요",
  "완료": "정상 상품 재고 복구 및 환불 완료",
  "불량": "불량 판정 · 판매 재고 미복구 · 환불 완료",
};

export default function ReturnsMaster() {
  const [error, setError] = useState("");
  const [busyId, setBusyId] = useState(null);
  const [filter, setFilter] = useState("전체");
  const list = usePagedList("admin/returns", { path: "/admin/returns", extraParams: { status: filter === "전체" ? "" : filter } });
  const { rows, loading } = list;
  const loadRows = list.reload;

  async function completeInspection(row, condition) {
    const label = condition === "NORMAL" ? "정상 상품" : "불량 상품";
    const message = condition === "NORMAL"
      ? `선택한 반품을 정상으로 검수할까요? 재고 +${row.qty}개 및 가상 환불이 기록됩니다.`
      : `선택한 반품을 불량으로 판정할까요? 판매 재고는 복구하지 않고 가상 환불만 기록합니다.`;
    if (!window.confirm(message)) return;
    setBusyId(row.returnId);
    setError("");
    try {
      const res = await apiFetch(`/admin/returns/${row.returnId}/inspection`, {
        method: "PUT",
        body: JSON.stringify({ condition }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || `${label} 검수 처리에 실패했습니다.`);
      await loadRows();
    } catch (e) {
      setError(e.message || "검수 처리 중 오류가 발생했습니다.");
    } finally {
      setBusyId(null);
    }
  }

  const visibleRows = rows;

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div><p className="data-table-page__breadcrumb">주문·결제</p><h2>반품</h2><TableApiInfo table="fact_return" api="/api/admin/returns" /></div>
        <button className="btn btn--outline btn--small" onClick={loadRows} disabled={loading}>새로고침</button>
      </div>
      <p style={{ fontSize: 13, color: "#666", marginBottom: 16 }}>
        반품 접수 후 스케줄러가 수거중 → 검수대기로 전환합니다. 검수 결과를 확정해야 환불이 기록되며, 정상 상품만 판매 가능 재고로 복구됩니다.
      </p>
      <div style={{ display: "flex", gap: 8, marginBottom: 16, flexWrap: "wrap" }}>
        {["전체", "접수", "수거중", "검수대기", "완료", "불량"].map((status) => (
          <button key={status} className={`btn btn--small ${filter === status ? "btn--primary" : "btn--outline"}`} onClick={() => setFilter(status)}>{status}</button>
        ))}
      </div>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (주문상품 번호·사유·상태 등)" />
      {list.error && <p className="form-error" style={{ marginBottom: 12 }}>{list.error}</p>}
      {error && <p className="form-error" style={{ marginBottom: 12 }}>{error}</p>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : visibleRows.length === 0 ? <p className="data-table-page__loading">{list.filtered || filter !== "전체" ? "검색 결과가 없습니다." : "반품 내역이 없습니다."}</p>
        : <div className="data-table-wrap"><table>
          <thead><tr>
            <SortTh columnKey="returnId" {...list.sortProps}>반품 ID</SortTh><th>주문번호</th><th>고객</th><th>상품</th><th>옵션</th><SortTh columnKey="qty" {...list.sortProps}>수량</SortTh><SortTh columnKey="claimReasonCd" {...list.sortProps}>사유</SortTh><SortTh columnKey="status" {...list.sortProps}>상태</SortTh><th>환불예정액</th><th>작업</th>
          </tr></thead>
          <tbody>{visibleRows.map((row) => (
            <tr key={row.returnId}>
              <td>{row.returnId}</td>
              <td>{row.orderId}</td>
              <td>{row.customerId || "비회원"}</td>
              <td>{row.productName || row.productId}<div style={{ color: "#888", fontSize: 11 }}>{row.productId}</div></td>
              <td>{[row.color, row.size].filter(Boolean).join(" / ") || "—"}</td>
              <td>{row.qty}</td>
              <td title={row.reason}>{row.claimReasonCd || "—"}<div style={{ color: "#888", fontSize: 11 }}>{row.reason || "—"}</div></td>
              <td><span title={STATUS_HELP[row.status] || ""}>{row.status}</span><div style={{ color: "#888", fontSize: 11 }}>{STATUS_HELP[row.status] || ""}</div></td>
              <td>{Number(row.refundAmount || 0).toLocaleString()}원</td>
              <td>{row.status === "검수대기" ? <div style={{ display: "flex", gap: 4, minWidth: 170 }}>
                <button className="btn btn--primary btn--small" disabled={busyId === row.returnId} onClick={() => completeInspection(row, "NORMAL")}>정상 검수</button>
                <button className="btn btn--outline btn--small" disabled={busyId === row.returnId} onClick={() => completeInspection(row, "DEFECT")}>불량 판정</button>
              </div> : "—"}</td>
            </tr>
          ))}</tbody>
        </table></div>}
      <ListPager {...list.pagerProps} />
    </div>
  );
}
