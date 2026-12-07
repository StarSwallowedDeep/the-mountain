import { useState } from "react";
import { usePagedList } from "../hooks/usePagedList";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";


export default function CsInquiries() {
  const list = usePagedList("admin/crm/inquiries", { path: "/admin/crm/inquiries" });
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [selected, setSelected] = useState(null);
  const [reply, setReply] = useState("");
  const [submitting, setSubmitting] = useState(false);

  function openReply(row) { setSelected(row); setReply(row.reply || ""); }

  async function handleReply(e) {
    e.preventDefault();
    setSubmitting(true);
    try {
      const res = await apiFetch(`/admin/crm/inquiries/${selected.inquiryId}/reply`, {
        method: "PUT",
        body: JSON.stringify({ reply }),
      });
      if (res.ok) { setSelected(null); await loadPage(page); }
      else { const d = await res.json().catch(() => ({})); alert(d.message || "답변 실패"); }
    } finally { setSubmitting(false); }
  }

  async function handleDelete(row) {
    if (!window.confirm("선택한 문의를 삭제하시겠습니까?")) return;
    const res = await apiFetch(`/admin/crm/inquiries/${row.inquiryId}`, { method: "DELETE" });
    if (res.ok || res.status === 204) await loadPage(page);
    else alert("삭제 실패");
  }

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div><p className="data-table-page__breadcrumb">고객·CRM</p><h2>CS 문의</h2><TableApiInfo table="fact_cs_inquiry" api="/api/admin/crm/inquiries" /></div>
      </div>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (고객 ID·유형·제목 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : rows.length === 0 ? <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "문의가 없습니다."}</p>
        : (
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <SortTh columnKey="inquiryId" {...list.sortProps}>문의 ID</SortTh>
                  <SortTh columnKey="customerId" {...list.sortProps}>고객 ID</SortTh>
                  <SortTh columnKey="inquiryType" {...list.sortProps}>유형</SortTh>
                  <SortTh columnKey="title" {...list.sortProps}>제목</SortTh>
                  <SortTh columnKey="status" style={{ width: 80 }} {...list.sortProps}>상태</SortTh>
                  <SortTh columnKey="createdAt" style={{ width: 110 }} {...list.sortProps}>등록일</SortTh>
                  <th style={{ width: 120 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.inquiryId}>
                    <td>{row.inquiryId}</td>
                    <td>{row.customerId}</td>
                    <td>{row.inquiryType}</td>
                    <td style={{ maxWidth: 200, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{row.title}</td>
                    <td>
                      <span style={{
                        padding: "2px 8px", borderRadius: 4, fontSize: 12,
                        background: row.status === "완료" ? "#2e7d32" : row.status === "처리중" ? "#f0a500" : "#9e9e9e",
                        color: "#fff"
                      }}>{row.status}</span>
                    </td>
                    <td style={{ fontSize: 12 }}>{row.createdAt?.slice(0, 10)}</td>
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button className="btn btn--outline btn--small" style={{ fontSize: 11 }} onClick={() => openReply(row)}>
                          {row.reply ? "답변수정" : "답변"}
                        </button>
                        <button className="btn btn--small" style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDelete(row)}>삭제</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      <ListPager {...list.pagerProps} />

      {selected && (
        <div className="modal-overlay" onClick={() => setSelected(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 560 }}>
            <div className="modal__header">
              <h2>CS 문의 답변</h2>
              <button className="modal__close" onClick={() => setSelected(null)}>✕</button>
            </div>
            <div className="modal__body admin-form">
              <label className="admin-form__field">
                <span>문의 ID (읽기 전용)</span>
                <input value={selected.inquiryId ?? ""} readOnly disabled />
              </label>
              <div style={{ background: "var(--bg-subtle, #f5f5f0)", borderRadius: 6, padding: "12px 16px", marginBottom: 16 }}>
                <p style={{ fontSize: 13, fontWeight: 600, marginBottom: 4 }}>[{selected.inquiryType}] {selected.title}</p>
                <p style={{ fontSize: 13, color: "#555", whiteSpace: "pre-wrap" }}>{selected.content || "내용 없음"}</p>
                <p style={{ fontSize: 12, color: "#999", marginTop: 8 }}>{selected.customerId} · {selected.createdAt?.slice(0, 10)}</p>
              </div>
              <form onSubmit={handleReply}>
                <label className="admin-form__field">
                  <span>답변 내용 *</span>
                  <textarea value={reply} onChange={(e) => setReply(e.target.value)} required rows={5}
                    style={{ width: "100%", padding: "8px 10px", borderRadius: 6, border: "1px solid #ddd", resize: "vertical", fontSize: 13 }} />
                </label>
                <div className="modal__actions">
                  <button type="button" className="btn btn--outline" onClick={() => setSelected(null)}>취소</button>
                  <button type="submit" className="btn btn--primary" disabled={submitting}>{submitting ? "처리 중…" : "답변 등록"}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
