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

const RESOURCES = [
  {
    key: "dim-supplier", label: "공급업체", idField: "supplierId", nameField: "supplierName",
    columns: [
      { key: "supplierId", label: "공급업체 ID" },
      { key: "supplierName", label: "공급업체명" },
      { key: "supplierType", label: "공급업체 유형" },
      { key: "country", label: "국가" },
    ],
    fields: [
      { key: "supplierId",    label: "공급업체 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "supplierName",  label: "공급업체명",   required: true },
      {
        key: "supplierType",
        label: "공급업체 유형",
        type: "select",
        required: true,
        options: [
          { value: "원단", label: "원단" },
          { value: "충전재", label: "충전재" },
          { value: "부자재", label: "부자재" },
          { value: "임가공", label: "임가공" },
        ],
      },
      { key: "country",       label: "국가" },
    ],
  },
  {
    key: "dim-material", label: "소재", idField: "materialId", nameField: "materialName",
    columns: [
      { key: "materialId", label: "소재 ID" },
      { key: "materialName", label: "소재명" },
      { key: "materialType", label: "유형" },
      { key: "functionality", label: "기능성" },
      { key: "grade", label: "등급" },
      { key: "supplierId", label: "공급업체", reference: true },
    ],
    fields: [
      { key: "materialId",   label: "소재 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "materialName", label: "소재명",     required: true },
      { key: "materialType", label: "유형", required: true },
      { key: "functionality", label: "기능성 (방수/방한/투습/통기성)" },
      { key: "grade",        label: "등급" },
      { key: "supplierId",   label: "공급업체", reference: true, required: true },
    ],
  },
];

export default function PurchaseMaster() {
  const { tab: tabParam } = useParams();
  const resource = RESOURCES.find((r) => r.key === tabParam) ?? RESOURCES[0];

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">구매·발주</p>
          <h2>마스터 데이터 관리</h2>
          <TableApiInfo resource={resource.key} />
        </div>
      </div>
      <MasterTabs base="/purchase/master" tabs={RESOURCES} active={resource.key} />
      <MasterTable key={resource.key} resource={resource} />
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
    if (!window.confirm(deleteConfirmMessage(row, id, undefined, masterRowLabel(resource, row)))) return;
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
