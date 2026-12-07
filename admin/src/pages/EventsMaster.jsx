import { deleteConfirmMessage, deleteWithUsageConfirm, masterRowLabel } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { isServerNameKey, serverNameOf } from "../config/serverNames";
import { kstNow } from "../utils/kstDate";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import MasterTabs from "../components/MasterTabs";
import TableApiInfo from "../components/TableApiInfo";
import { apiFetch, resolveImageUrl } from "../api/client";
import MasterFormField from "../components/MasterFormField";
import PlainSelect from "../components/PlainSelect";
import { ACTIVE_YN_OPTIONS, COUPON_TARGET_TYPE_OPTIONS, CUSTOMER_GRADE_OPTIONS, CUSTOMER_SEGMENT_OPTIONS, EVENT_TYPE_OPTIONS } from "../config/fieldOptions";

const TABS = [
  {
    key: "dim-coupon", label: "쿠폰", idField: "couponId", nameField: "couponName",
    columns: [
      { key: "couponId",      label: "쿠폰 ID" },
      { key: "couponName",    label: "쿠폰명" },
      { key: "discountValue", label: "할인금액" },
      { key: "issueCount",    label: "발급 수량" },
      { key: "usedCount",     label: "사용 수량" },
      { key: "validFrom",     label: "유효시작" },
      { key: "validTo",       label: "유효종료" },
    ],
    fields: [
      { key: "couponId",      label: "쿠폰 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "couponName",    label: "쿠폰명",        required: true },
      { key: "discountValue", label: "할인금액",      type: "number", required: true },
      { key: "issueCount",    label: "발급 수량",      type: "number", auto: true, defaultValue: "0", placeholder: "발급 시 자동 증가" },
      { key: "usedCount",     label: "사용 수량",      type: "number", auto: true, defaultValue: "0", placeholder: "사용 시 자동 증가" },
      { key: "validFrom",     label: "유효시작",      type: "date", required: true },
      { key: "validTo",       label: "유효종료",      type: "date", required: true },
    ],
  },
  {
    key: "dim-event", label: "이벤트", idField: "eventId", nameField: "eventName",
    columns: [
      { key: "eventId",    label: "이벤트 ID" },
      { key: "eventName",  label: "이벤트명" },
      { key: "eventType",  label: "유형" },
      { key: "startDate",  label: "시작일" },
      { key: "endDate",    label: "종료일" },
      { key: "channelId",  label: "채널", reference: true },
      { key: "promotionId", label: "연결 프로모션", reference: true },
      { key: "targetCategoryId", label: "대상 카테고리", reference: true },
      { key: "linkUrl",    label: "연결 주소" },
      { key: "description", label: "설명" },
      { key: "isActive",   label: "활성" },
    ],
    fields: [
      { key: "eventId",     label: "이벤트 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "eventName",   label: "이벤트명",                                       required: true },
      { key: "eventType",   label: "유형", type: "select", options: EVENT_TYPE_OPTIONS, required: true },
      { key: "startDate",   label: "시작일",     type: "date", required: true },
      { key: "endDate",     label: "종료일",     type: "date", required: true },
      { key: "channelId",   label: "채널", reference: true },
      { key: "promotionId", label: "연결 프로모션 (선택)", reference: true },
      { key: "targetCategoryId", label: "대상 카테고리 (선택)", reference: true },
      { key: "linkUrl",     label: "연결 주소" },
      { key: "description", label: "설명" },
      { key: "isActive",    label: "활성", type: "select", options: ACTIVE_YN_OPTIONS, defaultValue: "Y", required: true },
    ],
  },
];

export default function EventsMaster() {
  const { tab: tabParam } = useParams();
  const tab = TABS.find((t) => t.key === tabParam) ?? TABS[0];

  return (
    <div className="data-table-page">
      <div className="data-table-page__head"><div><p className="data-table-page__breadcrumb">이벤트·프로모션</p><h2>마스터 데이터 관리</h2><TableApiInfo resource={tab.key} /></div></div>
      <MasterTabs base="/events/master" tabs={TABS} active={tab.key} />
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
  const [issueForm, setIssueForm] = useState({ targetType: "ALL", targetValue: "" });
  const [customerKeyword, setCustomerKeyword] = useState("");
  const [customerResults, setCustomerResults] = useState([]);
  const [customerSearching, setCustomerSearching] = useState(false);
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState("");
  const [eventFile, setEventFile] = useState(null);
  const [eventPreview, setEventPreview] = useState("");

  useEffect(() => {
    if (!eventFile) { setEventPreview(""); return undefined; }
    const url = URL.createObjectURL(eventFile);
    setEventPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [eventFile]);


  function openCreate() { const init = {}; tab.fields.forEach((f) => { init[f.key] = f.defaultValue ?? ""; }); setForm(init); setEventFile(null); setError(""); setResult(""); setModal({ mode: "create" }); }
  function openEdit(row) { setForm({ ...row }); setEventFile(null); setError(""); setResult(""); setModal({ mode: "edit" }); }
  function openIssue(row) {
    setIssueForm({ targetType: "ALL", targetValue: "" });
    setCustomerKeyword("");
    setCustomerResults([]);
    setSelectedCustomer(null);
    setError("");
    setResult("");
    setModal({ mode: "issue", row });
  }
  function openAggregate(row) { setResult(""); setModal({ mode: "aggregate", row }); }

  async function handleCustomerSearch() {
    if (!customerKeyword.trim()) {
      setError("고객명 또는 고객 ID를 입력해 주세요.");
      return;
    }
    setCustomerSearching(true);
    setError("");
    setCustomerResults([]);
    try {
      const res = await apiFetch(`/admin/events/customers/search?keyword=${encodeURIComponent(customerKeyword.trim())}`);
      const d = await res.json().catch(() => ({}));
      if (!res.ok) {
        setError(d.message || "고객 검색에 실패했습니다.");
        return;
      }
      setCustomerResults(Array.isArray(d) ? d : []);
      if (!Array.isArray(d) || d.length === 0) setError("검색 결과가 없습니다.");
    } catch {
      setError("고객 검색 중 오류가 발생했습니다.");
    } finally {
      setCustomerSearching(false);
    }
  }

  function selectCustomer(customer) {
    setSelectedCustomer(customer);
    setIssueForm((p) => ({ ...p, targetValue: customer.customerId }));
    setCustomerKeyword(`${customer.name} (${customer.customerId})`);
    setCustomerResults([]);
    setError("");
  }

  function handleEventFileChange(e) {
    const file = e.target.files?.[0] || null;
    if (file && !file.type.startsWith("image/")) { setError("이미지 파일만 업로드할 수 있습니다."); e.target.value = ""; return; }
    if (file && file.size > 10 * 1024 * 1024) { setError("이미지는 10MB 이하로 선택해 주세요."); e.target.value = ""; return; }
    setError("");
    setEventFile(file);
  }

  async function uploadEventImage(eventId, file) {
    const formData = new FormData();
    formData.append("file", file);
    const res = await apiFetch(`/dim-event/${eventId}/image`, { method: "POST", body: formData });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || "이미지 업로드에 실패했습니다.");
    return data;
  }

  async function handleDeleteEventImage() {
    if (!form.imageUrl || !window.confirm("현재 이미지를 삭제하시겠습니까?")) return;
    setSubmitting(true); setError("");
    try {
      const res = await apiFetch(`/dim-event/${form.eventId}/image`, { method: "DELETE" });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "이미지 삭제에 실패했습니다."); return; }
      setForm((p) => ({ ...p, imageUrl: "" }));
      await loadPage(page);
    } finally { setSubmitting(false); }
  }

  async function handleSubmit(e) {
    e.preventDefault(); setSubmitting(true); setError("");
    try {
      const now = kstNow();
      const payload = { ...form, createdAt: now, updatedAt: now };
      // 쿠폰·이벤트 ID는 DB에서 자동 생성되므로 요청 본문에 포함하지 않습니다.
      delete payload[tab.idField];
      // 서버가 관리하는 auto 필드(쿠폰 발급·사용 수량)는 요청에서 제외한다.
      tab.fields.filter((f) => f.auto).forEach((f) => delete payload[f.key]);
      const res = modal.mode === "create"
        ? await apiFetch(`/${tab.key}`, { method: "POST", body: JSON.stringify(payload) })
        : await apiFetch(`/${tab.key}/${form[tab.idField]}`, { method: "PUT", body: JSON.stringify(payload) });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "오류가 발생했습니다."); return; }
      if (tab.key === "dim-event" && eventFile) {
        const eventId = modal.mode === "create" ? d.eventId : form.eventId;
        try {
          await uploadEventImage(eventId, eventFile);
        } catch (err) {
          // 이벤트는 이미 저장되었으므로 수정 모드로 전환해 중복 등록을 막는다.
          if (modal.mode === "create") { setForm((p) => ({ ...p, ...d })); setModal({ mode: "edit" }); }
          setError(`이벤트는 저장되었지만 이미지 업로드에 실패했습니다: ${err.message}`);
          await loadPage(page);
          return;
        }
      }
      setModal(null); await loadPage(page);
    } finally { setSubmitting(false); }
  }

  async function handleIssue(e) {
    e.preventDefault();
    if (issueForm.targetType === "CUSTOMER" && (!selectedCustomer || selectedCustomer.customerId !== issueForm.targetValue)) {
      setError("쿠폰을 발급할 고객을 먼저 검색하고 선택해 주세요.");
      return;
    }
    if (["GRADE", "SEGMENT"].includes(issueForm.targetType) && !issueForm.targetValue) {
      setError("발급 대상을 선택해 주세요.");
      return;
    }
    setSubmitting(true); setResult(""); setError("");
    try {
      const res = await apiFetch(`/admin/events/coupons/${modal.row.couponId}/issue`, {
        method: "POST", body: JSON.stringify(issueForm),
      });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "발급 실패"); return; }
      if (d.targetType === "CUSTOMER" && d.issued === 0) {
        setResult("이미 해당 고객에게 발급된 쿠폰입니다. 중복 발급하지 않았습니다.");
      } else if (d.targetType === "CUSTOMER") {
        setResult(`${selectedCustomer.name}님에게 쿠폰 발급 완료`);
      } else {
        setResult(`${d.issued}명에게 발급 완료 (대상: ${d.targetType})`);
      }
      await loadPage(page);
    } finally { setSubmitting(false); }
  }

  async function handleAggregate() {
    setSubmitting(true); setResult(""); setError("");
    try {
      const res = await apiFetch(`/admin/events/events/${modal.row.eventId}/aggregate`, { method: "POST", body: "{}" });
      const d = await res.json().catch(() => ({}));
      if (!res.ok) { setError(d.message || "집계 실패"); return; }
      setResult(`집계 완료: ${d.aggregated}건 (${d.period})`);
    } finally { setSubmitting(false); }
  }

  async function handleDelete(row) {
    const id = row[tab.idField];
    if (!window.confirm(deleteConfirmMessage(row, id, undefined, masterRowLabel(tab, row)))) return;
    const res = await deleteWithUsageConfirm(`/${tab.key}/${id}`);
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
        : (<div className="data-table-wrap"><table>
            <thead><tr>{tab.columns.map((c) => <SortTh key={c.key} columnKey={c.key} sortable={!isServerNameKey(c.key)} {...list.sortProps}>{c.label}</SortTh>)}<th style={{ width: 140 }}>작업</th></tr></thead>
            <tbody>{rows.map((row, i) => (
              <tr key={i}>
                {tab.columns.map((c) => <td key={c.key}>{c.reference ? (serverNameOf(row, c.key) ?? row[c.key] ?? "—") : row[c.key] ?? "—"}</td>)}
                <td><div style={{ display: "flex", gap: 3 }}>
                  <button className="btn btn--outline btn--small" style={{ fontSize: 10 }} onClick={() => openEdit(row)}>수정</button>
                  {tab.key === "dim-coupon" && <button className="btn btn--small" style={{ fontSize: 10, background: "#2e7d32", color: "#fff", border: "none" }} onClick={() => openIssue(row)}>발급</button>}
                  {tab.key === "dim-event" && <button className="btn btn--small" style={{ fontSize: 10, background: "#2e7d32", color: "#fff", border: "none" }} onClick={() => openAggregate(row)}>집계</button>}
                  <button className="btn btn--small" style={{ fontSize: 10, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDelete(row)}>삭제</button>
                </div></td>
              </tr>
            ))}</tbody>
          </table></div>)}
      <ListPager {...list.pagerProps} />

      {(modal?.mode === "create" || modal?.mode === "edit") && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480, maxHeight: "80vh", overflowY: "auto" }}>
            <div className="modal__header"><h2>{modal.mode === "create" ? `${tab.label} 등록` : `${tab.label} 수정`}</h2><button className="modal__close" onClick={() => setModal(null)}>✕</button></div>
            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {tab.fields.filter((f) => !(modal.mode === "create" && f.hideOnCreate)).map((f) => (
                <MasterFormField key={f.key} field={f} form={form} setForm={setForm} mode={modal.mode} />
              ))}
              {tab.key === "dim-event" && (
                <div className="admin-form__field">
                  <span>이벤트 이미지</span>
                  {(eventPreview || form.imageUrl) ? (
                    <div style={{ marginTop: 4 }}>
                      <img
                        src={eventPreview || resolveImageUrl(form.imageUrl)}
                        alt="이벤트 이미지 미리보기"
                        style={{ width: "100%", maxHeight: 200, objectFit: "cover", borderRadius: "var(--radius)", border: "1px solid var(--line)" }}
                      />
                      {!eventPreview && form.imageUrl && (
                        <p style={{ margin: "6px 0 10px", color: "var(--stone)", fontSize: 11, wordBreak: "break-all" }}>{form.imageUrl}</p>
                      )}
                    </div>
                  ) : (
                    <p style={{ margin: "4px 0 10px", color: "var(--stone)", fontSize: 12 }}>등록된 이미지가 없습니다.</p>
                  )}
                  <input type="file" accept="image/jpeg,image/png,image/webp" onChange={handleEventFileChange} style={{ fontSize: 12 }} />
                  {eventFile && (
                    <p style={{ margin: "6px 0 0", color: "var(--stone)", fontSize: 11 }}>선택한 파일: {eventFile.name} (저장 시 업로드됩니다)</p>
                  )}
                  {modal.mode === "edit" && form.imageUrl && (
                    <div style={{ marginTop: 10 }}>
                      <button type="button" className="btn btn--small" style={{ background: "var(--rust)", color: "#fff", border: "none" }} onClick={handleDeleteEventImage} disabled={submitting}>이미지 삭제</button>
                    </div>
                  )}
                </div>
              )}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions"><button type="button" className="btn btn--outline" onClick={() => setModal(null)}>취소</button><button type="submit" className="btn btn--primary" disabled={submitting}>{submitting ? "처리 중…" : modal.mode === "create" ? "등록" : "저장"}</button></div>
            </form>
          </div>
        </div>
      )}

      {modal?.mode === "issue" && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 420 }}>
            <div className="modal__header"><h2>쿠폰 발급 — {modal.row.couponName}</h2><button className="modal__close" onClick={() => setModal(null)}>✕</button></div>
            <form onSubmit={handleIssue} className="modal__body admin-form">
              <label className="admin-form__field"><span>발급 대상</span>
                <PlainSelect value={issueForm.targetType} options={COUPON_TARGET_TYPE_OPTIONS} onChange={(next) => {
                  setIssueForm({ targetType: next, targetValue: "" });
                  setCustomerKeyword("");
                  setCustomerResults([]);
                  setSelectedCustomer(null);
                  setError("");
                  setResult("");
                }} required />
              </label>
              {issueForm.targetType === "GRADE" && (
                <label className="admin-form__field"><span>등급 선택</span>
                  <PlainSelect value={issueForm.targetValue} options={CUSTOMER_GRADE_OPTIONS.map((g) => ({ value: g, label: g }))} onChange={(next) => setIssueForm((p) => ({ ...p, targetValue: next }))} placeholder="선택" />
                </label>
              )}
              {issueForm.targetType === "SEGMENT" && (
                <label className="admin-form__field"><span>세그먼트 선택</span>
                  <PlainSelect value={issueForm.targetValue} options={CUSTOMER_SEGMENT_OPTIONS.map((s) => ({ value: s, label: s }))} onChange={(next) => setIssueForm((p) => ({ ...p, targetValue: next }))} placeholder="선택" />
                </label>
              )}
              {issueForm.targetType === "CUSTOMER" && (
                <div className="admin-form__field">
                  <span>고객 검색 (이름 또는 고객 ID)</span>
                  <div style={{ display: "flex", gap: 6 }}>
                    <input
                      type="text"
                      value={customerKeyword}
                      placeholder="고객명 또는 고객 ID 입력"
                      onChange={(e) => {
                        setCustomerKeyword(e.target.value);
                        setSelectedCustomer(null);
                        setCustomerResults([]);
                        setIssueForm((p) => ({ ...p, targetValue: "" }));
                        setError("");
                      }}
                      onKeyDown={(e) => { if (e.key === "Enter") { e.preventDefault(); handleCustomerSearch(); } }}
                      style={{ flex: 1, minWidth: 0, padding: "8px 10px", border: "1px solid #ddd", borderRadius: 6 }}
                    />
                    <button type="button" className="btn btn--outline btn--small" onClick={handleCustomerSearch} disabled={customerSearching}>
                      {customerSearching ? "검색 중…" : "검색"}
                    </button>
                  </div>
                  {customerResults.length > 0 && (
                    <div style={{ marginTop: 8, maxHeight: 180, overflowY: "auto", border: "1px solid #eee", borderRadius: 6, padding: 6 }}>
                      {customerResults.map((customer) => (
                        <button
                          key={customer.customerId}
                          type="button"
                          className="btn btn--outline btn--small"
                          onClick={() => selectCustomer(customer)}
                          style={{ width: "100%", display: "flex", justifyContent: "space-between", marginBottom: 4, textAlign: "left" }}
                        >
                          <span>{customer.name} <span style={{ color: "#777" }}>({customer.customerId})</span></span>
                          <span style={{ color: "#777" }}>{customer.grade || "등급 없음"}</span>
                        </button>
                      ))}
                    </div>
                  )}
                  {selectedCustomer && (
                    <div style={{ marginTop: 8, padding: 10, border: "1px solid #b7d9bd", borderRadius: 6, background: "#f4faf5", fontSize: 13 }}>
                      <strong>발급 대상 선택 완료</strong>
                      <div>{selectedCustomer.name} ({selectedCustomer.customerId})</div>
                      <div style={{ color: "#666" }}>등급: {selectedCustomer.grade || "미지정"}</div>
                    </div>
                  )}
                  <p style={{ margin: "6px 0 0", color: "#777", fontSize: 11 }}>탈퇴 회원과 비회원(GUEST)은 검색 결과에서 제외됩니다.</p>
                </div>
              )}
              {result && <p style={{ color: "#2e7d32", fontSize: 13, fontWeight: 600 }}>{result}</p>}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions"><button type="button" className="btn btn--outline" onClick={() => setModal(null)}>닫기</button><button type="submit" className="btn btn--primary" disabled={submitting || (issueForm.targetType === "CUSTOMER" && !selectedCustomer) || (["GRADE", "SEGMENT"].includes(issueForm.targetType) && !issueForm.targetValue)}>{submitting ? "발급 중…" : "발급하기"}</button></div>
            </form>
          </div>
        </div>
      )}

      {modal?.mode === "aggregate" && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 400 }}>
            <div className="modal__header"><h2>이벤트 매출 집계</h2><button className="modal__close" onClick={() => setModal(null)}>✕</button></div>
            <div className="modal__body admin-form">
              <p style={{ fontSize: 13, marginBottom: 16 }}>
                <strong>{modal.row.eventName}</strong><br />
                기간: {modal.row.startDate} ~ {modal.row.endDate}<br />
                프로모션이 연결되면 그 프로모션 대상 상품만, 아니면 기간 전체 매출을 상품·채널별로 다시 집계합니다(이벤트 채널이 있으면 그 채널만).<br />
                매일 새벽에 진행 중인 이벤트는 자동으로 다시 집계되며, 이 버튼으로 지금 바로 실행할 수도 있습니다.
              </p>
              {result && <p style={{ color: "#2e7d32", fontSize: 13, fontWeight: 600 }}>{result}</p>}
              {error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{error}</p>}
              <div className="modal__actions"><button type="button" className="btn btn--outline" onClick={() => setModal(null)}>닫기</button><button type="button" className="btn btn--primary" onClick={handleAggregate} disabled={submitting}>{submitting ? "집계 중…" : "집계 실행"}</button></div>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
