import { useEffect, useMemo, useState } from "react";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

const CLAIM_TYPES = {
  결제완료: ["취소"],
  배송완료: ["반품", "교환"],
  교환완료: ["반품", "교환"],
};

const REASONS = {
  취소: ["단순 변심", "주문 실수", "배송 지연", "기타"],
  반품: ["상품 불량", "오배송", "단순 변심", "기타"],
  교환: ["상품 불량", "오배송", "사이즈 교환", "색상 교환", "기타"],
};

// 한글 사유 → 사유 코드(서버 ClaimReasonCodes) 매핑
const REASON_CODE_MAP = {
  "단순 변심": { 취소: "CUSTOMER", 반품: "CHANGE_MIND", 교환: "CHANGE_MIND" },
  "주문 실수": { 취소: "CUSTOMER" },
  "배송 지연": { 취소: "CUSTOMER" },
  "상품 불량": { 반품: "DEFECT", 교환: "DEFECT" },
  "오배송":   { 반품: "MISSHIP", 교환: "MISSHIP" },
  "사이즈 교환": { 교환: "CHANGE_MIND" },
  "색상 교환":   { 교환: "CHANGE_MIND" },
  "기타":     { 취소: "CUSTOMER", 반품: "CHANGE_MIND", 교환: "CHANGE_MIND" },
};

export default function ClaimModal({ order, onClose, onSuccess }) {
  const availableTypes = CLAIM_TYPES[order.status] || [];
  const [claimType, setClaimType] = useState(availableTypes[0] || "");
  const [selectedReason, setSelectedReason] = useState("");
  const [customReason, setCustomReason] = useState("");
  // 반품·교환은 품목마다 남은 신청 가능 수량(claimableQty) 안에서 수량을 정한다. 남은 수량이 0인 품목은 고를 수 없다.
  const remainingOf = (it) => it.claimableQty ?? it.qty;
  const [selectedSeqs, setSelectedSeqs] = useState(
    (order.items || []).filter((it) => remainingOf(it) > 0).map((it) => it.orderItemSeq)
  );
  const [claimQtys, setClaimQtys] = useState(() =>
    Object.fromEntries((order.items || []).map((it) => [it.orderItemSeq, remainingOf(it)]))
  );
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [products, setProducts] = useState([]);
  const [productsLoading, setProductsLoading] = useState(false);
  const [exchangeProductIds, setExchangeProductIds] = useState(() =>
    Object.fromEntries((order.items || []).map((it) => [it.orderItemSeq, it.productId]))
  );

  useEffect(() => {
    if (claimType !== "교환" || products.length > 0) return;
    let cancelled = false;
    async function loadAllProducts() {
      setProductsLoading(true);
      setError("");
      try {
        const all = [];
        let page = 0;
        let totalPages = 1;
        do {
          const res = await fetch(`${BASE_URL}/dim-product?page=${page}&size=200`);
          if (!res.ok) throw new Error("상품 옵션을 불러오지 못했습니다.");
          const data = await res.json();
          const content = Array.isArray(data) ? data : (Array.isArray(data.content) ? data.content : []);
          all.push(...content);
          totalPages = Number(data.totalPages || (content.length === 200 ? page + 2 : page + 1));
          page += 1;
          if (content.length === 0) break;
        } while (page < totalPages);
        if (!cancelled) setProducts(all);
      } catch (e) {
        if (!cancelled) setError(e.message || "교환 상품 옵션을 불러오지 못했습니다.");
      } finally {
        if (!cancelled) setProductsLoading(false);
      }
    }
    loadAllProducts();
    return () => { cancelled = true; };
  }, [claimType, products.length]);

  const productsById = useMemo(() => new Map(products.map((p) => [String(p.productId), p])), [products]);

  function exchangeOptions(item) {
    const source = productsById.get(String(item.productId));
    if (!source) return [];
    const sourceStyle = String(source.styleCode ?? "").trim();
    const sourceColor = String(source.color ?? "").trim();
    const sourceSize = String(source.size ?? "").trim();
    return products.filter((p) => {
      if (String(p.styleCode ?? "").trim() !== sourceStyle) return false;
      if (["단종", "입고예정"].includes(String(p.statusCode ?? "").trim())) return false;
      const color = String(p.color ?? "").trim();
      const size = String(p.size ?? "").trim();
      if (["상품 불량", "오배송"].includes(selectedReason)) return String(p.productId) === String(source.productId);
      if (selectedReason === "사이즈 교환") return color === sourceColor && size !== sourceSize;
      if (selectedReason === "색상 교환") return size === sourceSize && color !== sourceColor;
      return true;
    });
  }

  function chooseReason(reasonOption) {
    setSelectedReason(reasonOption);
    if (claimType !== "교환") return;
    const selectedItems = (order.items || []).filter((item) => selectedSeqs.includes(item.orderItemSeq));
    setExchangeProductIds((prev) => {
      const next = { ...prev };
      selectedItems.forEach((item) => {
        if (["사이즈 교환", "색상 교환"].includes(reasonOption)) {
          next[item.orderItemSeq] = "";
        } else if (["상품 불량", "오배송"].includes(reasonOption)) {
          next[item.orderItemSeq] = item.productId;
        } else if (!next[item.orderItemSeq]) {
          next[item.orderItemSeq] = item.productId;
        }
      });
      return next;
    });
  }

  if (availableTypes.length === 0) return null;

  const reason = selectedReason === "기타" ? customReason : selectedReason;

  function toggleSeq(seq) {
    const isSelected = selectedSeqs.includes(seq);
    setSelectedSeqs((prev) => isSelected ? prev.filter((s) => s !== seq) : [...prev, seq]);
    if (claimType === "교환") {
      const item = (order.items || []).find((entry) => entry.orderItemSeq === seq);
      setExchangeProductIds((prev) => ({
        ...prev,
        [seq]: isSelected ? (prev[seq] || item?.productId || "")
          : (["사이즈 교환", "색상 교환"].includes(selectedReason) ? "" : (prev[seq] || item?.productId || "")),
      }));
    }
  }

  async function submit(e) {
    e.preventDefault();
    if (!reason.trim()) { setError("사유를 입력해주세요."); return; }
    if (claimType !== "취소" && selectedSeqs.length === 0) {
      setError("대상 상품을 선택해주세요."); return;
    }
    if (claimType === "교환") {
      const missingOption = selectedSeqs.some((seq) => !exchangeProductIds[seq]);
      if (missingOption) {
        setError("선택한 각 상품의 교환받을 사이즈/색상을 선택해주세요.");
        return;
      }
    }
    setSubmitting(true); setError("");
    try {
      const claimReasonCd = (REASON_CODE_MAP[selectedReason] || {})[claimType] || "CUSTOMER";
      const res = await fetch(`${BASE_URL}/orders/${order.orderId}/claims`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          claimType,
          reason,
          claimReasonCd,
          orderItemSeqs: claimType === "취소" ? [] : selectedSeqs,
          quantities: claimType === "취소"
            ? undefined
            : Object.fromEntries(selectedSeqs.map((seq) => [seq, claimQtys[seq]])),
          exchangeProductIds: claimType === "교환"
            ? Object.fromEntries(selectedSeqs.map((seq) => [seq, exchangeProductIds[seq]]))
            : undefined,
        }),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.message || "처리 중 오류가 발생했습니다."); return; }
      onSuccess(data);
    } catch { setError("오류가 발생했습니다."); }
    finally { setSubmitting(false); }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal__header">
          <h2>교환/반품 신청</h2>
          <button className="modal__close" onClick={onClose} aria-label="닫기">✕</button>
        </div>

        <form onSubmit={submit} className="modal__body">
          {/* 신청 유형 */}
          {availableTypes.length > 1 && (
            <div className="modal__field">
              <label>신청 유형<span className="req"> *</span></label>
              <div className="option-pills">
                {availableTypes.map((t) => (
                  <button type="button" key={t} className={claimType === t ? "is-active" : ""} onClick={() => { setClaimType(t); setSelectedReason(""); }}>
                    {t}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* 아이템 선택 (취소 제외) */}
          {claimType !== "취소" && (order.items || []).length > 0 && (
            <div className="modal__field"><p style={{ fontSize: 12, color: "#666" }}>상품별로 신청할 수량을 정할 수 있습니다. 반품 상품은 회수·검수 후 환불 처리됩니다.</p></div>
          )}
          {claimType !== "취소" && (order.items || []).length > 0 && (
            <div className="modal__field">
              <label>대상 상품<span className="req"> *</span></label>
              {(order.items || []).map((it, i) => (
                <div key={i} className={`claim-item${selectedSeqs.includes(it.orderItemSeq) ? " is-selected" : ""}`}>
                  <div className="claim-item__row">
                  <label className="modal__checkbox-item claim-item__check">
                    <input
                      type="checkbox"
                      checked={selectedSeqs.includes(it.orderItemSeq)}
                      disabled={remainingOf(it) <= 0}
                      onChange={() => toggleSeq(it.orderItemSeq)}
                    />
                    <span className="claim-item__info">
                      <span className="claim-item__name">{it.productName || it.productId}</span>
                      <span className="claim-item__opt">
                        {[it.color, it.size].filter(Boolean).join(" / ")} · 주문 {it.qty}개
                        {remainingOf(it) <= 0 && " · 이미 반품·교환 접수됨"}
                        {remainingOf(it) > 0 && remainingOf(it) < it.qty && ` · 신청 가능 ${remainingOf(it)}개`}
                      </span>
                    </span>
                  </label>
                  {selectedSeqs.includes(it.orderItemSeq) && remainingOf(it) > 1 && (() => {
                    const q = claimQtys[it.orderItemSeq] ?? remainingOf(it);
                    const setQ = (n) => setClaimQtys((prev) => ({ ...prev, [it.orderItemSeq]: n }));
                    return (
                      <div className="claim-stepper" aria-label="신청 수량">
                        <button type="button" onClick={() => setQ(q - 1)} disabled={q <= 1} aria-label="수량 감소">−</button>
                        <span>{q}</span>
                        <button type="button" onClick={() => setQ(q + 1)} disabled={q >= remainingOf(it)} aria-label="수량 증가">+</button>
                      </div>
                    );
                  })()}
                  </div>
                  {claimType === "교환" && selectedSeqs.includes(it.orderItemSeq) && (
                    <label className="claim-item__exchange">
                      <span>교환받을 옵션<span className="req"> *</span></span>
                      <select
                        className="claim-item__select"
                        value={exchangeProductIds[it.orderItemSeq] || ""}
                        disabled={productsLoading}
                        onChange={(e) => setExchangeProductIds((prev) => ({ ...prev, [it.orderItemSeq]: e.target.value }))}
                        required
                      >
                        <option value="">사이즈/색상 선택</option>
                        {exchangeOptions(it).map((p) => (
                          <option key={p.productId} value={p.productId}>
                            {[p.productName, p.color, p.size, p.statusCode === "품절" ? "재입고 대기" : ""].filter(Boolean).join(" · ")}
                          </option>
                        ))}
                      </select>
                      {productsLoading && <small>옵션 불러오는 중…</small>}
                      {!productsLoading && products.length > 0 && exchangeOptions(it).length === 0 && (
                        <small style={{ color: "#b45309" }}>선택한 사유에 맞는 교환 옵션이 없습니다. 다른 사유나 옵션을 선택해주세요.</small>
                      )}
                    </label>
                  )}
                </div>
              ))}
            </div>
          )}

          {/* 사유 선택 */}
          <div className="modal__field">
            <label>사유<span className="req"> *</span></label>
            <div className="option-pills">
              {(REASONS[claimType] || []).map((r) => (
                <button type="button" key={r} className={selectedReason === r ? "is-active" : ""} onClick={() => chooseReason(r)}>
                  {r}
                </button>
              ))}
            </div>
            {selectedReason === "기타" && (
              <textarea
                className="modal__textarea"
                value={customReason}
                onChange={(e) => setCustomReason(e.target.value)}
                placeholder="사유를 직접 입력해주세요."
                rows={3}
              />
            )}
          </div>

          {error && <p className="form-error">{error}</p>}

          <div className="modal__actions">
            <button type="button" className="btn btn--outline" onClick={onClose}>취소</button>
            <button type="submit" className="btn btn--primary" disabled={submitting}>
              {submitting ? "처리 중…" : "신청하기"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
