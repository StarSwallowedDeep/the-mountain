import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
const GUEST_ID_KEY = "the-mountain-guest-id";

function hasValidPrice(value) {
  if (value === null || value === undefined || value === "") return false;
  const price = Number(value);
  return Number.isFinite(price) && price > 0;
}

function formatPrice(value) {
  return `${Number(value).toLocaleString("ko-KR")}원`;
}

function getPriceInfo(item) {
  const finalPrice = Number(item.price || 0);
  const regularPrice = Number(item.regularPrice ?? finalPrice);
  const qty = Number(item.qty || 0);

  const hasPrice = hasValidPrice(finalPrice);

  const hasPromotion =
    hasPrice &&
    hasValidPrice(regularPrice) &&
    regularPrice > finalPrice;

  const discountRate = hasPromotion
    ? Number(item.discountRate) > 0
      ? Number(item.discountRate)
      : Math.round((1 - finalPrice / regularPrice) * 100)
    : 0;

  return {
    hasPrice,
    hasPromotion,
    finalPrice,
    regularPrice,
    discountRate,
    finalSubtotal: hasPrice ? finalPrice * qty : null,
    regularSubtotal: hasPromotion ? regularPrice * qty : null,
    promotionDiscount: hasPromotion
      ? (regularPrice - finalPrice) * qty
      : 0,
  };
}

export default function Checkout() {
  const {
    items,
    totalPrice,
    clearCart,
    hasPricePending,
    isLoading,
  } = useCart();

  const { user, apiFetch } = useAuth();
  const navigate = useNavigate();

  const [payMethod, setPayMethod] = useState("카드");
  const [form, setForm] = useState({
    name: "",
    phone: "",
    address: "",
  });
  const [guestEmail, setGuestEmail] = useState("");
  const [couponAmount, setCouponAmount] = useState(0);
  const [selectedCouponId, setSelectedCouponId] = useState("");
  const [myCoupons, setMyCoupons] = useState([]);
  const [pointAmount, setPointAmount] = useState(0);
  const [pointBalance, setPointBalance] = useState(0);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!user) return;

    apiFetch(`${BASE_URL}/coupons/my`)
      .then((response) => response.json())
      .then((data) => setMyCoupons(
        (Array.isArray(data) ? data : []).filter((c) => c.used !== "Y" && !c.expired)
      ))
      .catch(() => {});
  }, [user]);

  useEffect(() => {
    if (!user) return;

    apiFetch(`${BASE_URL}/auth/me`)
      .then((response) => response.json())
      .then((data) => {
        if (!data?.address) return;
        const saved = `${data.zipcode ? `(${data.zipcode}) ` : ""}${data.address}`;
        // 마이페이지에 저장된 주소를 채우되, 이미 입력한 값이 있으면 덮어쓰지 않는다(수정 가능).
        setForm((current) => (current.address ? current : { ...current, address: saved }));
      })
      .catch(() => {});
  }, [user]);

  function handleCouponSelect(couponId) {
    setSelectedCouponId(couponId);

    if (!couponId) {
      setCouponAmount(0);
      return;
    }

    const found = myCoupons.find(
      (coupon) => String(coupon.couponId) === String(couponId)
    );

    setCouponAmount(
      found ? Number(found.discountValue) : 0
    );
  }

  useEffect(() => {
    if (!user) return;

    apiFetch(`${BASE_URL}/points/balance`)
      .then((response) => response.json())
      .then((data) => setPointBalance(data.balance ?? 0))
      .catch(() => {});
  }, [user]);

  const hasPendingPrice =
    Boolean(hasPricePending) ||
    items.some((item) => !hasValidPrice(item.price));

  const priceInfos = items.map(getPriceInfo);

  const promotionDiscountTotal = priceInfos.reduce(
    (sum, info) => sum + info.promotionDiscount,
    0
  );

  const regularTotalPrice = totalPrice + promotionDiscountTotal;

  const hasPromotion = promotionDiscountTotal > 0;

  const shippingFee = hasPendingPrice
    ? null
    : totalPrice >= 70000
      ? 0
      : 3000;

  // 서버와 같은 규칙: 쿠폰은 상품 합계를 넘지 않고, 포인트는 결제 예정액(상품+배송비-쿠폰)을 넘지 않는다.
  const appliedCouponAmount = hasPendingPrice ? 0 : Math.min(couponAmount, totalPrice);
  const maxPointAmount = hasPendingPrice
    ? 0
    : Math.max(0, Math.min(pointBalance, totalPrice + shippingFee - appliedCouponAmount));

  const netAmount = hasPendingPrice
    ? null
    : Math.max(
        0,
        totalPrice + shippingFee - appliedCouponAmount - pointAmount
      );

  function updateForm(key, value) {
    setForm((current) => ({
      ...current,
      [key]: value,
    }));
  }

  async function submitOrder(event) {
    event.preventDefault();

    if (isLoading) {
      setError("장바구니 정보를 불러오는 중입니다. 잠시 후 다시 시도해주세요.");
      return;
    }

    if (hasPendingPrice) {
      setError("판매 가격이 등록되지 않은 상품이 있습니다. 가격 등록 후 주문할 수 있습니다.");
      return;
    }

    if (!form.name || !form.phone || !form.address) return;

    if (!user && !guestEmail) {
      setError("비회원 주문 시 이메일을 입력해주세요.");
      return;
    }

    setSubmitting(true);
    setError("");

    const guestId = !user
      ? sessionStorage.getItem(GUEST_ID_KEY)
      : null;

    try {
      const response = await apiFetch(`${BASE_URL}/orders`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          shippingName: form.name,
          shippingPhone: form.phone,
          shippingAddress: form.address,
          paymentMethod: payMethod,
          couponAmount,
          couponId: selectedCouponId || null,
          pointAmount,
          guestEmail: !user ? guestEmail : null,
          guestId,
        }),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        setError(
          data.message ||
          data.detail ||
          "주문 처리 중 오류가 발생했습니다."
        );
        return;
      }

      await clearCart();

      navigate("/order-complete", {
        state: {
          orderId: data.orderId,
          netAmount: data.netAmount,
          isGuest: data.isGuest,
          email: !user ? guestEmail : null,
        },
      });
    } catch {
      setError("주문 처리 중 오류가 발생했습니다. 다시 시도해주세요.");
    } finally {
      setSubmitting(false);
    }
  }

  if (isLoading) {
    return (
      <div className="container page-empty">
        <p>장바구니 정보를 불러오는 중...</p>
      </div>
    );
  }

  if (items.length === 0) {
    return (
      <div className="container page-empty">
        <p>주문할 상품이 없습니다.</p>
      </div>
    );
  }

  return (
    <div className="container page-checkout">
      <h1>주문/결제</h1>

      {hasPendingPrice && (
        <p className="form-error" role="alert">
          판매 가격이 등록되지 않은 상품이 있습니다.
          가격이 등록될 때까지 주문할 수 없습니다.
        </p>
      )}

      <form onSubmit={submitOrder} className="checkout-form">
        {!user && (
          <section className="checkout-block">
            <h2>비회원 주문</h2>

            <label>
              이메일{" "}
              <span style={{ color: "var(--stone)", fontWeight: 400 }}>
                (주문 조회에 사용)
              </span>
              <input
                type="email"
                value={guestEmail}
                onChange={(event) =>
                  setGuestEmail(event.target.value)
                }
                placeholder="example@email.com"
                required
              />
            </label>
          </section>
        )}

        <section className="checkout-block">
          <h2>배송 정보</h2>

          <label>
            받는 분<span className="req"> *</span>
            <input
              value={form.name}
              onChange={(event) =>
                updateForm("name", event.target.value)
              }
              required
            />
          </label>

          <label>
            연락처<span className="req"> *</span>
            <input
              value={form.phone}
              onChange={(event) =>
                updateForm("phone", event.target.value)
              }
              placeholder="010-0000-0000"
              required
            />
          </label>

          <label>
            배송지 주소<span className="req"> *</span>
            <input
              value={form.address}
              onChange={(event) =>
                updateForm("address", event.target.value)
              }
              required
            />
          </label>
        </section>

        <section className="checkout-block">
          <h2>주문 상품 ({items.length})</h2>

          <div className="checkout-items">
            {items.map((item) => {
              const info = getPriceInfo(item);

              return (
                <div key={item.cartId} className="checkout-item">
                  <img
                    src={item.productImage}
                    alt={item.productName}
                  />

                  <div>
                    {item.brandName && (
                      <p className="product-card__brand">{item.brandName}</p>
                    )}
                    <p>{item.productName}</p>

                    <p className="checkout-item__option">
                      {item.color} / {item.size} · {item.qty}개
                    </p>

                    {info.hasPromotion && (
                      <div
                        style={{
                          display: "flex",
                          flexDirection: "column",
                          gap: 3,
                          marginTop: 5,
                          fontSize: 12,
                        }}
                      >
                        <span style={{ color: "var(--rust)", fontWeight: 600 }}>
                          {info.discountRate}% 할인
                        </span>

                        {item.promotionName && (
                          <span style={{ color: "var(--stone)" }}>
                            {item.promotionName}
                          </span>
                        )}

                        <span
                          style={{
                            color: "var(--stone)",
                            textDecoration: "line-through",
                          }}
                        >
                          {formatPrice(info.regularSubtotal)}
                        </span>
                      </div>
                    )}
                  </div>

                  <span>
                    {info.hasPrice
                      ? formatPrice(info.finalSubtotal)
                      : "가격 준비중"}
                  </span>
                </div>
              );
            })}
          </div>
        </section>

        {user && (
          <section className="checkout-block">
            <h2>할인 적용</h2>

            <label>
              쿠폰 선택
              <select
                value={selectedCouponId}
                onChange={(event) =>
                  handleCouponSelect(event.target.value)
                }
                disabled={hasPendingPrice}
              >
                <option value="">쿠폰을 선택하세요</option>

                {myCoupons.map((coupon) => (
                  <option
                    key={coupon.couponId}
                    value={coupon.couponId}
                  >
                    {coupon.couponName} (
                    {Number(coupon.discountValue).toLocaleString()}
                    원 할인) · {coupon.validTo}까지
                  </option>
                ))}
              </select>

              {myCoupons.length === 0 && (
                <span style={{ fontSize: 12, color: "var(--stone)" }}>
                  사용 가능한 쿠폰이 없습니다.
                </span>
              )}
            </label>

            <label>
              포인트 사용
              <span
                style={{
                  fontSize: 12,
                  color: "var(--stone)",
                  marginLeft: 8,
                }}
              >
                보유 {pointBalance.toLocaleString()}P
              </span>

              <div
                style={{
                  display: "flex",
                  gap: 8,
                  alignItems: "center",
                }}
              >
                <input
                  type="number"
                  min="0"
                  max={maxPointAmount}
                  value={pointAmount}
                  onChange={(event) =>
                    setPointAmount(
                      Math.min(
                        maxPointAmount,
                        Math.max(0, Number(event.target.value))
                      )
                    )
                  }
                  placeholder="사용할 포인트 입력"
                  style={{ flex: 1 }}
                  disabled={hasPendingPrice}
                />

                <button
                  type="button"
                  className="btn btn--outline btn--small"
                  onClick={() => setPointAmount(maxPointAmount)}
                  disabled={pointBalance === 0 || hasPendingPrice}
                >
                  전액 사용
                </button>
              </div>
            </label>
          </section>
        )}

        <section className="checkout-block">
          <h2>결제 수단</h2>

          <div className="option-pills">
            {[
              { key: "카드", label: "신용/체크카드" },
              { key: "간편결제", label: "간편결제" },
              { key: "무통장", label: "무통장입금" },
            ].map((method) => (
              <button
                type="button"
                key={method.key}
                className={
                  payMethod === method.key ? "is-active" : ""
                }
                onClick={() => setPayMethod(method.key)}
              >
                {method.label}
              </button>
            ))}
          </div>
        </section>

        <section className="checkout-summary">
          <div className="cart-summary__row">
            <span>상품금액</span>
            <span>
              {hasPendingPrice
                ? "가격 준비중"
                : formatPrice(regularTotalPrice)}
            </span>
          </div>

          {hasPromotion && !hasPendingPrice && (
            <div className="cart-summary__row cart-summary__row--discount">
              <span>프로모션 할인</span>
              <span style={{ color: "var(--rust)" }}>
                -{formatPrice(promotionDiscountTotal)}
              </span>
            </div>
          )}

          <div className="cart-summary__row">
            <span>배송비</span>
            <span>
              {hasPendingPrice
                ? "가격 확인 후 계산"
                : shippingFee === 0
                  ? "무료"
                  : formatPrice(shippingFee)}
            </span>
          </div>

          {!hasPendingPrice && appliedCouponAmount > 0 && (
            <div className="cart-summary__row cart-summary__row--discount">
              <span>쿠폰 할인</span>
              <span>-{formatPrice(appliedCouponAmount)}</span>
            </div>
          )}

          {!hasPendingPrice && pointAmount > 0 && (
            <div className="cart-summary__row cart-summary__row--discount">
              <span>포인트 사용</span>
              <span>-{formatPrice(pointAmount)}</span>
            </div>
          )}

          <div className="cart-summary__row cart-summary__row--total">
            <span>총 결제금액</span>
            <span>
              {hasPendingPrice
                ? "가격 준비중"
                : formatPrice(netAmount)}
            </span>
          </div>

          {error && (
            <p className="form-error" role="alert">
              {error}
            </p>
          )}

          <button
            type="submit"
            className="btn btn--primary btn--full"
            disabled={submitting || hasPendingPrice || isLoading}
          >
            {submitting
              ? "결제 처리 중…"
              : hasPendingPrice
                ? "가격 준비중"
                : `${formatPrice(netAmount)} 결제하기`}
          </button>
        </section>
      </form>
    </div>
  );
}
