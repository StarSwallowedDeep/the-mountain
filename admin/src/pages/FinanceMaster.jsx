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
import PlainSelect from "../components/PlainSelect";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import { apiFetch } from "../api/client";
import { ACCOUNT_EXPENSE_CATEGORY_OPTIONS, ACCOUNT_REVENUE_CATEGORY_OPTIONS, ACCOUNT_TYPE_OPTIONS, FIXED_ASSET_CATEGORY_OPTIONS } from "../config/fieldOptions";

const toOptions = (values) => values.map((v) => ({ value: v, label: v }));

// 다른 필드 값(유형)에 따라 선택지가 달라지는 select 는 optionsByType 을 쓴다.
const selectOptions = (field, form) => (field.optionsByType ? field.optionsByType[form.accountType] : field.options) || [];

const TABS = [
  {
    key: "dim-account", label: "계정", idField: "accountId", nameField: "accountName",
    columns: [{ key: "accountId", label: "계정 ID" }, { key: "accountName", label: "계정명" }, { key: "accountType", label: "유형" }, { key: "accountCategory", label: "분류" }],
    fields: [
      { key: "accountId", label: "계정 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "accountName", label: "계정명", required: true },
      {
        // 유형·비용 분류는 계정 ID 접두사에 반영되어 서버가 변경을 막으므로 수정 시 읽기 전용
        key: "accountType", label: "유형", type: "select", required: true, readonlyOnEdit: true,
        options: ACCOUNT_TYPE_OPTIONS,
      },
      {
        // 수익·비용 계정만 분류가 있고, 손익계산서 항목을 정한다. 계정 ID 접두사에 반영되어 수정 시 읽기 전용
        key: "accountCategory", label: "분류", type: "select", required: false, readonlyOnEdit: true,
        showWhen: { field: "accountType", value: ["수익", "비용"] },
        optionsByType: { "수익": ACCOUNT_REVENUE_CATEGORY_OPTIONS, "비용": ACCOUNT_EXPENSE_CATEGORY_OPTIONS },
      },
    ],
  },
  {
    key: "dim-cost-center", label: "비용센터", idField: "costCenterId", nameField: "costCenterName",
    columns: [{ key: "costCenterId", label: "비용센터 ID" }, { key: "costCenterName", label: "비용센터명" }, { key: "orgId", label: "조직" }],
    fields: [
      { key: "costCenterId", label: "비용센터 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "costCenterName", label: "비용센터명", required: true },
      { key: "orgId", label: "조직", required: true, type: "organization" },
    ],
  },
  {
    key: "dim-fixed-asset", label: "고정자산", idField: "assetId", nameField: "assetName",
    columns: [
      { key: "assetId", label: "자산 ID" },
      { key: "assetName", label: "자산명" },
      { key: "assetCategory", label: "자산분류" },
      { key: "orgId", label: "조직" },
      { key: "acquisitionDate", label: "취득일" },
      { key: "acquisitionCost", label: "취득원가" },
      { key: "usefulLifeYears", label: "내용연수(년)" },
    ],
    fields: [
      { key: "assetId", label: "자산 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "assetName", label: "자산명", required: true },
      { key: "assetCategory", label: "자산분류", type: "select", required: true, options: toOptions(FIXED_ASSET_CATEGORY_OPTIONS) },
      { key: "orgId", label: "조직", required: true, type: "organization" },
      { key: "acquisitionDate", label: "취득일", type: "date", required: true },
      { key: "acquisitionCost", label: "취득원가", type: "number", required: true },
      { key: "usefulLifeYears", label: "내용연수(년)", type: "number", required: true },
    ],
  },
];

export default function FinanceMaster() {
  const { tab: tabParam } = useParams();
  const tab = TABS.find((t) => t.key === tabParam) ?? TABS[0];

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">재무·회계</p>
          <h2>마스터 데이터 관리</h2>
          <TableApiInfo resource={tab.key} />
        </div>
      </div>
      <MasterTabs base="/finance/master" tabs={TABS} active={tab.key} />
      <MasterTable key={tab.key} tab={tab} />
    </div>
  );
}

function MasterTable({ tab }) {
  const list = usePagedList(tab.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() {
    const init = {};
    tab.fields.forEach((f) => { init[f.key] = f.defaultValue ?? ""; });
    setForm(init);
    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    setForm({ ...row });
    setError("");
    setModal({ mode: "edit" });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");
    try {
      const now = kstNow();
      const payload = { ...form, createdAt: now, updatedAt: now };
      // DB에서 자동 생성되는 내부 PK는 등록·수정 요청 본문에 포함하지 않습니다.
      tab.fields.filter((field) => field.generatedId).forEach((field) => delete payload[field.key]);
      if (tab.key === "dim-account") {
        if (payload.accountType === "비용") payload.accountCategory = payload.accountCategory || "GEN";
        else if (payload.accountType === "수익") payload.accountCategory = payload.accountCategory || "영업수익";
        else delete payload.accountCategory;
      }

      // 조직 ID는 선택한 조직의 숫자형 PK로 API에 전송합니다.
      const hasOrganizationField = tab.fields.some((field) => field.key === "orgId");
      if (hasOrganizationField) {
        payload.orgId = form.orgId === "" || form.orgId == null
          ? null
          : Number(form.orgId);
      }

      const res = modal.mode === "create"
        ? await apiFetch(`/${tab.key}`, { method: "POST", body: JSON.stringify(payload) })
        : await apiFetch(`/${tab.key}/${form[tab.idField]}`, { method: "PUT", body: JSON.stringify(payload) });

      const d = await res.json().catch(() => ({}));
      if (!res.ok) {
        setError(d.message || "오류가 발생했습니다.");
        return;
      }
      setModal(null);
      await loadPage(page);
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    const id = row[tab.idField];
    if (!window.confirm(deleteConfirmMessage(row, id, undefined, masterRowLabel(tab, row)))) return;
    const res = await deleteWithUsageConfirm(`/${tab.key}/${id}`);
    if (res === null) return;
    if (res.ok || res.status === 204) await loadPage(page);
    else {
      const d = await res.json().catch(() => ({}));
      alert(d.message || "삭제 실패");
    }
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
              <thead>
                <tr>
                  {tab.columns.map((c) => <SortTh key={c.key} columnKey={c.key} sortable={!isServerNameKey(c.key)} {...list.sortProps}>{c.label}</SortTh>)}
                  <th style={{ width: 100 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row, i) => (
                  <tr key={row[tab.idField] ?? i}>
                    {tab.columns.map((c) => (
                      <td key={c.key}>
                        {c.key === "orgId" ? (row.orgName || row.orgId || "—") : row[c.key] ?? "—"}
                      </td>
                    ))}
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button className="btn btn--outline btn--small" style={{ fontSize: 11 }} onClick={() => openEdit(row)}>수정</button>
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
      {modal && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480 }}>
            <div className="modal__header">
              <h2>{modal.mode === "create" ? `${tab.label} 등록` : `${tab.label} 수정`}</h2>
              <button className="modal__close" onClick={() => setModal(null)}>✕</button>
            </div>
            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {tab.fields.filter((f) => !(modal.mode === "create" && f.hideOnCreate)
                && (!f.showWhen || [].concat(f.showWhen.value).includes(form[f.showWhen.field]))).map((f) => (
                <label key={f.key} className="admin-form__field">
                  <span>{f.label}{f.required && " *"}</span>
                  {f.type === "select" ? (
                    <PlainSelect
                      value={form[f.key] ?? ""}
                      options={[
                        ...(form[f.key] && !selectOptions(f, form).some((option) => option.value === form[f.key])
                          ? [{ value: String(form[f.key]), label: `${form[f.key]} (기존 값)` }]
                          : []),
                        ...selectOptions(f, form).map((option) => ({ value: String(option.value), label: String(option.label) })),
                      ]}
                      onChange={(next) => setForm((p) => ({
                        ...p,
                        [f.key]: next,
                        ...(tab.key === "dim-account" && f.key === "accountType"
                          ? { accountCategory: next === "비용" ? "GEN" : next === "수익" ? "영업수익" : "" }
                          : {}),
                      }))}
                      required={f.required}
                      disabled={modal.mode === "edit" && f.readonlyOnEdit}
                    />
                  ) : f.type === "organization" ? (
                    <SearchableSelect
                      value={form.orgId == null ? "" : String(form.orgId)}
                      source={referenceSource("orgId")}
                      onChange={(next) => setForm((p) => ({ ...p, orgId: next }))}
                      placeholder="조직을 검색하세요"
                      required={f.required}
                    />
                  ) : (
                    <input
                      type={f.type || "text"}
                      value={form[f.key] ?? ""}
                      onChange={(e) => setForm((p) => ({ ...p, [f.key]: e.target.value }))}
                      required={f.required}
                      disabled={modal.mode === "edit" && f.readonlyOnEdit}
                    />
                  )}
                </label>
              ))}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setModal(null)}>취소</button>
                <button type="submit" className="btn btn--primary" disabled={submitting}>
                  {submitting ? "처리 중…" : modal.mode === "create" ? "등록" : "저장"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
