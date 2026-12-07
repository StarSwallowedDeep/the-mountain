import { deleteConfirmMessage, deleteWithUsageConfirm, masterRowLabel } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { isServerNameKey } from "../config/serverNames";
import { kstNow } from "../utils/kstDate";
import { useState } from "react";
import { useParams } from "react-router-dom";
import MasterTabs from "../components/MasterTabs";
import TableApiInfo from "../components/TableApiInfo";
import { apiFetch } from "../api/client";
import { serverNameOf } from "../config/serverNames";
import { toReferenceValue } from "../config/masterIdReferences";
import MasterFormField from "../components/MasterFormField";
import SalesOrgTable from "./SalesOrgTable";
import { CHANNEL_TYPE_OPTIONS, STORE_GRADE_OPTIONS } from "../config/fieldOptions";

const SALES_ORG_TAB = { key: "dim-sales-org", label: "영업 조직" };

const RESOURCES = [
  {
    key: "dim-channel", label: "채널", idField: "channelId", nameField: "channelName",
    columns: [
      { key: "channelId",      label: "채널 ID" },
      { key: "channelName",    label: "채널명" },
      { key: "channelType",    label: "유형" },
      { key: "commissionRate", label: "수수료율(%)" },
      { key: "salesOrgId",     label: "영업 조직", reference: true },
    ],
    fields: [
      { key: "channelId",      label: "채널 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "channelName",    label: "채널명",                                           required: true },
      { key: "channelType",    label: "유형", type: "select", options: CHANNEL_TYPE_OPTIONS, required: true },
      { key: "commissionRate", label: "수수료율(%)",                                        type: "number" },
      { key: "salesOrgId",     label: "영업 조직", reference: true },
    ],
  },
  {
    key: "dim-store", label: "매장", idField: "storeId", nameField: "storeName",
    columns: [
      { key: "storeId",    label: "매장 ID" },
      { key: "storeName",  label: "매장명" },
      { key: "channelId",  label: "채널", reference: true },
      { key: "region",     label: "지역" },
      { key: "storeGrade", label: "상권등급" },
    ],
    fields: [
      { key: "storeId",    label: "매장 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "storeName",  label: "매장명",             required: true },
      { key: "channelId",  label: "채널", reference: true, required: true },
      { key: "region",     label: "지역", required: true },
      { key: "storeGrade", label: "상권등급", type: "select", options: STORE_GRADE_OPTIONS },
    ],
  },
];

export default function SalesMaster() {
  const { tab: tabParam } = useParams();
  const tabs = [...RESOURCES, SALES_ORG_TAB];
  const active = tabs.find((t) => t.key === tabParam) ?? tabs[0];
  const resource = RESOURCES.find((r) => r.key === active.key);

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">영업·채널</p>
          <h2>마스터 데이터 관리</h2>
          <TableApiInfo resource={active.key} />
        </div>
      </div>
      <MasterTabs base="/sales/master" tabs={tabs} active={active.key} />
      {active.key === SALES_ORG_TAB.key
        ? <SalesOrgTable key={active.key} />
        : resource && <MasterTable key={resource.key} resource={resource} />}
    </div>
  );
}

function MasterTable({ resource }) {
  const list = usePagedList(resource.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() { const init = {}; resource.fields.forEach((f) => { init[f.key] = f.defaultValue ?? ""; }); setForm(init); setError(""); setModal({ mode: "create" }); }
  function openEdit(row) { setForm({ ...row }); setError(""); setModal({ mode: "edit" }); }

  async function handleSubmit(e) {
    e.preventDefault(); setSubmitting(true); setError("");
    try {
      const now = kstNow();
      const payload = { ...form, createdAt: now, updatedAt: now };
      // DB에서 자동 생성되는 내부 PK는 등록·수정 요청 본문에 포함하지 않습니다.
      resource.fields.filter((field) => field.generatedId).forEach((field) => delete payload[field.key]);
      resource.fields.filter((field) => field.reference).forEach((field) => {
        payload[field.key] = toReferenceValue(field.key, payload[field.key]);
      });
      const res = modal.mode === "create"
        ? await apiFetch(`/${resource.key}`, { method: "POST", body: JSON.stringify(payload) })
        : await apiFetch(`/${resource.key}/${form[resource.idField]}`, { method: "PUT", body: JSON.stringify(payload) });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "오류가 발생했습니다."); return; }
      setModal(null); await loadPage(page);
    } finally { setSubmitting(false); }
  }

  async function handleDelete(row) {
    const id = row[resource.idField];
    if (!window.confirm(deleteConfirmMessage(row, id, resource.label, masterRowLabel(resource, row)))) return;
    const res = await deleteWithUsageConfirm(`/${resource.key}/${id}`);
    if (res === null) return;
    if (res.ok || res.status === 204) await loadPage(page);
    else { const d = await res.json().catch(() => ({})); alert(d.message || "삭제 실패"); }
  }

  return (
    <>
      <HeadActions><button className="btn btn--primary btn--small" onClick={openCreate}>+ 등록</button></HeadActions>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (ID·이름·코드 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : rows.length === 0 ? <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}</p>
        : (
          <div className="data-table-wrap">
            <table>
              <thead><tr>{resource.columns.map((c) => <SortTh key={c.key} columnKey={c.key} sortable={!isServerNameKey(c.key)} {...list.sortProps}>{c.label}</SortTh>)}<th style={{ width: 100 }}>작업</th></tr></thead>
              <tbody>
                {rows.map((row, i) => (
                  <tr key={i}>
                    {resource.columns.map((c) => <td key={c.key}>{c.reference ? (serverNameOf(row, c.key) ?? row[c.key] ?? "—") : row[c.key] ?? "—"}</td>)}
                    <td><div style={{ display: "flex", gap: 4 }}>
                      <button className="btn btn--outline btn--small" style={{ fontSize: 11 }} onClick={() => openEdit(row)}>수정</button>
                      <button className="btn btn--small" style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDelete(row)}>삭제</button>
                    </div></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      <ListPager {...list.pagerProps} />
      {modal && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480 }}>
            <div className="modal__header"><h2>{modal.mode === "create" ? `${resource.label} 등록` : `${resource.label} 수정`}</h2><button className="modal__close" onClick={() => setModal(null)}>✕</button></div>
            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {resource.fields.filter((f) => !(modal.mode === "create" && f.hideOnCreate)).map((f) => (
                <MasterFormField key={f.key} field={f} form={form} setForm={setForm} mode={modal.mode} />
              ))}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setModal(null)}>취소</button>
                <button type="submit" className="btn btn--primary" disabled={submitting}>{submitting ? "처리 중…" : modal.mode === "create" ? "등록" : "저장"}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
