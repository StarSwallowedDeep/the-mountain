import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import MyPageLayout from "../components/MyPageLayout";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
const PRODUCT_TYPES = ["배송", "환불", "품질"]; // 주문 상품 선택 필요
const GENERAL_TYPE = "일반";
const INQUIRY_TYPES = [...PRODUCT_TYPES, GENERAL_TYPE];

export default function MyInquiry() {
  const { user, apiFetch } = useAuth();

  const [inquiries, setInquiries] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ inquiryType: GENERAL_TYPE, title: "", content: "", orderItemId: null });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [expanded, setExpanded] = useState(null);

  // 상품 관련 문의 시 주문 아이템 목록
  const [orderItems, setOrderItems] = useState([]);
  const [loadingItems, setLoadingItems] = useState(false);

  useEffect(() => { if (user) fetchInquiries(); }, []);

  // 상품 관련 유형 선택 시 주문 아이템 조회
  useEffect(() => {
    if (!user) return;
    if (PRODUCT_TYPES.includes(form.inquiryType)) {
      setLoadingItems(true);
      apiFetch(`${BASE_URL}/orders?customerId=${user.customerId}`)
        .then((r) => r.json())
        .then((data) => {
          const items = [];
          (Array.isArray(data) ? data : []).forEach((order) => {
            (order.items || []).forEach((it) => {
              items.push({
                orderItemId: it.orderItemSeq,
                label: `[${order.orderId.slice(-6)}] ${it.productName || it.productId} ${it.color} / ${it.size}`,
              });
            });
          });
          setOrderItems(items);
        })
        .catch(() => setOrderItems([]))
        .finally(() => setLoadingItems(false));
    } else {
      setOrderItems([]);
      setForm((f) => ({ ...f, orderItemId: null }));
    }
  }, [form.inquiryType]);

  async function fetchInquiries() {
    setIsLoading(true);
    try {
      const res = await apiFetch(`${BASE_URL}/inquiries`);
      const data = await res.json();
      setInquiries(Array.isArray(data) ? data : []);
    } catch { setInquiries([]); }
    finally { setIsLoading(false); }
  }

  async function submitInquiry(e) {
    e.preventDefault();
    if (PRODUCT_TYPES.includes(form.inquiryType) && !form.orderItemId) {
      setError("상품을 선택해주세요."); return;
    }
    setError(""); setSubmitting(true);
    try {
      const res = await apiFetch(`${BASE_URL}/inquiries`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(form),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.message); return; }
      setShowForm(false);
      setForm({ inquiryType: GENERAL_TYPE, title: "", content: "", orderItemId: null });
      await fetchInquiries();
    } catch { setError("오류가 발생했습니다."); }
    finally { setSubmitting(false); }
  }

  async function handleDelete(inquiryId) {
    if (!window.confirm("문의를 삭제하시겠습니까?")) return;
    try {
      const res = await apiFetch(`${BASE_URL}/inquiries/${inquiryId}`, { method: "DELETE" });
      if (res.ok) {
        setInquiries((prev) => prev.filter((q) => q.inquiryId !== inquiryId));
      } else {
        const data = await res.json();
        alert(data.message);
      }
    } catch { alert("오류가 발생했습니다."); }
  }

  function statusColor(status) {
    if (status === "완료") return "var(--spruce)";
    return "var(--stone)";
  }

  const isProductType = PRODUCT_TYPES.includes(form.inquiryType);

  if (!user) return <Navigate to="/login" replace />;

  return (
    <MyPageLayout title="1:1 문의">

      {!showForm && (
        <div style={{ marginBottom: 24, textAlign: "right" }}>
          <button className="btn btn--primary btn--small" onClick={() => setShowForm(true)}>문의 작성</button>
        </div>
      )}

      {showForm && (
        <form onSubmit={submitInquiry} className="inquiry-form">
          <div className="inquiry-form__field">
            <label>문의 유형<span className="req"> *</span></label>
            <div className="option-pills">
              {INQUIRY_TYPES.map((t) => (
                <button
                  type="button"
                  key={t}
                  className={form.inquiryType === t ? "is-active" : ""}
                  onClick={() => setForm((f) => ({ ...f, inquiryType: t, orderItemId: null }))}
                >
                  {t}
                </button>
              ))}
            </div>
          </div>

          {isProductType && (
            <div className="inquiry-form__field">
              <label>관련 상품<span className="req"> *</span></label>
              {loadingItems ? (
                <p style={{ fontSize: 13, color: "var(--stone)" }}>불러오는 중...</p>
              ) : orderItems.length === 0 ? (
                <p style={{ fontSize: 13, color: "var(--stone)" }}>해당 유형의 주문 상품이 없습니다.</p>
              ) : (
                <select
                  value={form.orderItemId ?? ""}
                  onChange={(e) => setForm((f) => ({ ...f, orderItemId: e.target.value ? Number(e.target.value) : null }))}
                  required
                >
                  <option value="">상품을 선택하세요</option>
                  {orderItems.map((it) => (
                    <option key={it.orderItemId} value={it.orderItemId}>{it.label}</option>
                  ))}
                </select>
              )}
            </div>
          )}

          <div className="inquiry-form__field">
            <label>제목<span className="req"> *</span></label>
            <input value={form.title} onChange={(e) => setForm((f) => ({ ...f, title: e.target.value }))} required />
          </div>
          <div className="inquiry-form__field">
            <label>내용<span className="req"> *</span></label>
            <textarea value={form.content} onChange={(e) => setForm((f) => ({ ...f, content: e.target.value }))} rows={5} required />
          </div>
          {error && <p className="form-error">{error}</p>}
          <div style={{ display: "flex", gap: 8 }}>
            <button type="submit" className="btn btn--primary btn--small" disabled={submitting}>{submitting ? "등록 중…" : "등록"}</button>
            <button type="button" className="btn btn--outline btn--small" onClick={() => { setShowForm(false); setError(""); }}>취소</button>
          </div>
        </form>
      )}

      {isLoading && <p className="empty-state">불러오는 중...</p>}
      {!isLoading && inquiries.length === 0 && <p className="empty-state">문의 내역이 없습니다.</p>}

      <div className="inquiry-list">
        {inquiries.map((q) => (
          <div key={q.inquiryId} className="inquiry-item">
            <div className="inquiry-item__head" onClick={() => setExpanded(expanded === q.inquiryId ? null : q.inquiryId)} style={{ cursor: "pointer" }}>
              <span className="inquiry-item__type">[{q.inquiryType}]</span>
              <span className="inquiry-item__title">{q.title}</span>
              <span className="inquiry-item__status" style={{ color: statusColor(q.status) }}>{q.status}</span>
              <span className="inquiry-item__date">{q.createdDate}</span>
              {q.status !== "완료" && (
                <button
                  className="btn btn--outline btn--small"
                  style={{ fontSize: 11, padding: "4px 10px" }}
                  onClick={(e) => { e.stopPropagation(); handleDelete(q.inquiryId); }}
                >삭제</button>
              )}
            </div>
            {expanded === q.inquiryId && (
              <div className="inquiry-item__body">
                <div className="inquiry-item__content">
                  <p className="inquiry-item__label">문의 내용</p>
                  <p>{q.content}</p>
                </div>
                {q.reply ? (
                  <div className="inquiry-item__reply">
                    <p className="inquiry-item__label">답변</p>
                    <p>{q.reply}</p>
                    <p className="inquiry-item__replied-at">{q.repliedAt?.slice(0, 10)}</p>
                  </div>
                ) : (
                  <p className="inquiry-item__no-reply">답변 대기 중입니다.</p>
                )}
              </div>
            )}
          </div>
        ))}
      </div>
    </MyPageLayout>
  );
}
