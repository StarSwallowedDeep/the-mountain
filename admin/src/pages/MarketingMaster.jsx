import { deleteConfirmMessage, deleteWithUsageConfirm } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { isServerNameKey } from "../config/serverNames";
import { kstNow } from "../utils/kstDate";
import { useState } from "react";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import MasterFormField from "../components/MasterFormField";
import { CAMPAIGN_TYPE_OPTIONS } from "../config/fieldOptions";

const RESOURCE = {
  key: "dim-campaign", label: "캠페인", idField: "campaignId",
  columns: [
    { key: "campaignId",  label: "캠페인 ID" },
    { key: "campaignName", label: "캠페인명" },
    { key: "campaignType", label: "유형" },
    { key: "startDate",    label: "시작일" },
    { key: "endDate",      label: "종료일" },
    { key: "budget",       label: "예산" },
  ],
  fields: [
    { key: "campaignId",   label: "캠페인 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
    { key: "campaignName", label: "캠페인명",                                       required: true },
    { key: "campaignType", label: "유형", type: "select", options: CAMPAIGN_TYPE_OPTIONS, required: true },
    { key: "startDate",    label: "시작일",   type: "date",   required: true },
    { key: "endDate",      label: "종료일",   type: "date",   required: true },
    { key: "budget",       label: "예산",       type: "number" },
  ],
};

export default function MarketingMaster() {
  const list = usePagedList(RESOURCE.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() { const init = {}; RESOURCE.fields.forEach((f) => { init[f.key] = ""; }); setForm(init); setError(""); setModal({ mode: "create" }); }
  function openEdit(row) { setForm({ ...row }); setError(""); setModal({ mode: "edit" }); }

  async function handleSubmit(e) {
    e.preventDefault(); setSubmitting(true); setError("");
    try {
      const now = kstNow();
      const payload = { ...form, createdAt: now, updatedAt: now };
      // 캠페인 ID는 DB에서 생성되므로 요청 본문에 포함하지 않습니다.
      delete payload.campaignId;
      const res = modal.mode === "create"
        ? await apiFetch(`/${RESOURCE.key}`, { method: "POST", body: JSON.stringify(payload) })
        : await apiFetch(`/${RESOURCE.key}/${form[RESOURCE.idField]}`, { method: "PUT", body: JSON.stringify(payload) });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "오류가 발생했습니다."); return; }
      setModal(null); await loadPage(page);
    } finally { setSubmitting(false); }
  }

  async function handleDelete(row) {
    const id = row[RESOURCE.idField];
    if (!window.confirm(deleteConfirmMessage(row, id))) return;
    const res = await deleteWithUsageConfirm(`/${RESOURCE.key}/${id}`);
    if (res === null) return;
    if (res.ok || res.status === 204) await loadPage(page);
    else { const d = await res.json().catch(() => ({})); alert(d.message || "삭제 실패"); }
  }

  return (
    <div className="data-table-page">
      <div className="data-table-page__head"><div><p className="data-table-page__breadcrumb">마케팅</p><h2>캠페인</h2><TableApiInfo resource={RESOURCE.key} /></div></div>
      <HeadActions><button className="btn btn--primary btn--small" onClick={openCreate}>+ 등록</button></HeadActions>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (ID·이름·코드 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : rows.length === 0 ? <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}</p>
        : (<div className="data-table-wrap"><table>
            <thead><tr>{RESOURCE.columns.map((c) => <SortTh key={c.key} columnKey={c.key} sortable={!isServerNameKey(c.key)} {...list.sortProps}>{c.label}</SortTh>)}<th style={{ width: 100 }}>작업</th></tr></thead>
            <tbody>{rows.map((row, i) => (<tr key={i}>{RESOURCE.columns.map((c) => <td key={c.key}>{row[c.key] ?? "—"}</td>)}<td><div style={{ display: "flex", gap: 4 }}><button className="btn btn--outline btn--small" style={{ fontSize: 11 }} onClick={() => openEdit(row)}>수정</button><button className="btn btn--small" style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDelete(row)}>삭제</button></div></td></tr>))}</tbody>
          </table></div>)}
      <ListPager {...list.pagerProps} />
      {modal && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480 }}>
            <div className="modal__header"><h2>{modal.mode === "create" ? "캠페인 등록" : "캠페인 수정"}</h2><button className="modal__close" onClick={() => setModal(null)}>✕</button></div>
            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {RESOURCE.fields.filter((f) => !(modal.mode === "create" && f.hideOnCreate)).map((f) => (
                <MasterFormField key={f.key} field={f} form={form} setForm={setForm} mode={modal.mode} />
              ))}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions"><button type="button" className="btn btn--outline" onClick={() => setModal(null)}>취소</button><button type="submit" className="btn btn--primary" disabled={submitting}>{submitting ? "처리 중…" : modal.mode === "create" ? "등록" : "저장"}</button></div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
