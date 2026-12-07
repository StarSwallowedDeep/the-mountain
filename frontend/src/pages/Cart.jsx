import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";

function hasValidPrice(value) {
  if (value === null || value === undefined || value === "") return false;
  const price = Number(value);
  return Number.isFinite(price) && price > 0;
}

function formatPrice(value) {
  return `${Number(value).toLocaleString("ko-KR")}원`;
}

function getItemPriceInfo(item) {
  const finalPrice = Number(item.price || 0);
  const regularPrice = Number(item.regularPrice ?? finalPrice);

  const hasPrice = hasValidPrice(finalPrice);

  const hasPromotion =
    hasPrice &&
    hasValidPrice(regularPrice) &&
    regularPrice > finalPrice;

  const discountAmount = hasPromotion
    ? regularPrice - finalPrice
    : 0;

  const discountRate = hasPromotion
    ? Math.round((discountAmount / regularPrice) * 100)
    : 0;

  const qty = Number(item.qty || 0);

  return {
    finalPrice,
    regularPrice,
    hasPrice,
    hasPromotion,
    discountAmount,
    discountRate,
    subtotal: hasPrice ? finalPrice * qty : null,
    regularSubtotal: hasPromotion ? regularPrice * qty : null,
    promotionDiscountTotal: discountAmount * qty,
  };
}

export default function Cart() {
  const {
    items,
    updateQty,
    removeItem,
    totalQty,
    totalPrice,
    hasPricePending,
    isLoading,
  } = useCart();

  const { user } = useAuth();
  const navigate = useNavigate();

  const [showOrderModal, setShowOrderModal] = useState(false);
  const [notice, setNotice] = useState("");

  if (isLoading) {
    return (
      <div className="container page-empty">
        <p>불러오는 중...</p>
      </div>
    );
  }

  if (items.length === 0) {
    return (
      <div className="container page-empty">
        <p>장바구니가 비어 있습니다.</p>
        <Link to="/products" className="btn btn--primary">
          쇼핑 계속하기
        </Link>
      </div>
    );
  }

  const containsUnpricedItem =
    Boolean(hasPricePending) ||
    items.some((item) => !hasValidPrice(item.price));

  const priceInfos = items.map(getItemPriceInfo);

  const promotionDiscountTotal = priceInfos.reduce(
    (sum, info) => sum + info.promotionDiscountTotal,
    0
  );

  const hasPromotion = promotionDiscountTotal > 0;

  const shippingFee = containsUnpricedItem
    ? null
    : totalPrice >= 70000
      ? 0
      : 3000;

  function handleOrder() {
    if (containsUnpricedItem) {
      setNotice(
        "가격이 등록되지 않은 상품이 있습니다. 가격 등록 후 주문할 수 있습니다."
      );
      return;
    }

    setNotice("");

    if (user) {
      navigate("/checkout");
    } else {
      setShowOrderModal(true);
    }
  }

  return (
    <div className="container page-cart">
      <h1>장바구니 ({totalQty})</h1>

      {containsUnpricedItem && (
        <p className="form-error" role="status">
          가격이 등록되지 않은 상품이 있습니다. 해당 상품은 가격 준비중으로 표시되며,
          가격이 등록될 때까지 주문할 수 없습니다.
        </p>
      )}

      <div className="cart-layout">
      <div className="cart-list">
        {items.map((item) => {
          const blocked =
            item.statusCode === "품절" ||
            item.statusCode === "단종";

          const info = getItemPriceInfo(item);

          return (
            <div
              key={item.cartId}
              className={`cart-item${blocked ? " cart-item--blocked" : ""}`}
            >
              <img src={item.productImage} alt={item.productName} />

              <div className="cart-item__info">
                {item.brandName && (
                  <p className="product-card__brand">{item.brandName}</p>
                )}
                <p className="cart-item__name">
                  {item.productName}
                </p>

                <p className="cart-item__option">
                  {item.color} / {item.size}
                </p>

                {blocked && (
                  <p className="cart-item__sold-out-warn">
                    {item.statusCode === "단종"
                      ? "⚠ 판매 중단된 상품입니다."
                      : "⚠ 품절된 상품입니다."}
                  </p>
                )}

                {!info.hasPrice && !blocked && (
                  <p className="cart-item__sold-out-warn">
                    가격 준비중
                  </p>
                )}

                <div className="qty-stepper">
                  <button
                    onClick={() =>
                      updateQty(item.cartId, Number(item.qty) - 1)
                    }
                    aria-label="수량 감소"
                    disabled={Number(item.qty) <= 1}
                  >
                    −
                  </button>

                  <span>{item.qty}</span>

                  <button
                    onClick={() =>
                      updateQty(item.cartId, Number(item.qty) + 1)
                    }
                    aria-label="수량 증가"
                  >
                    +
                  </button>
                </div>
              </div>

              <div className="cart-item__price">
                {blocked ? (
                  <span className="cart-item__sold-out-label">
                    {item.statusCode === "단종"
                      ? "판매 중단"
                      : "품절"}
                  </span>
                ) : info.hasPrice ? (
                  <div
                    style={{
                      display: "flex",
                      flexDirection: "column",
                      alignItems: "flex-end",
                      gap: 4,
                    }}
                  >
                    {info.hasPromotion && (
                      <>
                        <span
                          style={{
                            color: "var(--rust)",
                            fontSize: 12,
                            fontWeight: 700,
                          }}
                        >
                          {info.discountRate}% 할인
                        </span>

                        <span
                          style={{
                            fontSize: 12,
                            color: "var(--stone)",
                            textDecoration: "line-through",
                          }}
                        >
                          {formatPrice(info.regularSubtotal)}
                        </span>
                      </>
                    )}

                    <strong>
                      {formatPrice(info.subtotal)}
                    </strong>

                    {info.hasPromotion && (
                      <span
                        style={{
                          fontSize: 11,
                          color: "var(--rust)",
                        }}
                      >
                        {formatPrice(info.promotionDiscountTotal)} 할인
                      </span>
                    )}
                  </div>
                ) : (
                  <span>가격 준비중</span>
                )}
              </div>

              <button
                className="cart-item__remove"
                onClick={() => removeItem(item.cartId)}
                aria-label={`${item.productName} 장바구니에서 삭제`}
              >
                ✕
              </button>
            </div>
          );
        })}
      </div>

      <div className="cart-summary">
        <div className="cart-summary__row">
          <span>상품금액</span>
          <span>
            {containsUnpricedItem
              ? "가격 준비중"
              : formatPrice(totalPrice)}
          </span>
        </div>

        {hasPromotion && !containsUnpricedItem && (
          <div className="cart-summary__row">
            <span>프로모션 할인</span>
            <span style={{ color: "var(--rust)" }}>
              -{formatPrice(promotionDiscountTotal)}
            </span>
          </div>
        )}

        <div className="cart-summary__row">
          <span>배송비</span>
          <span>
            {shippingFee === null
              ? "가격 확인 후 계산"
              : shippingFee === 0
                ? "무료"
                : formatPrice(shippingFee)}
          </span>
        </div>

        <div className="cart-summary__row cart-summary__row--total">
          <span>총 결제금액</span>
          <span>
            {containsUnpricedItem
              ? "가격 준비중"
              : formatPrice(totalPrice + shippingFee)}
          </span>
        </div>

        {notice && (
          <p className="form-error" role="alert">
            {notice}
          </p>
        )}

        <button
          className="btn btn--primary btn--full"
          onClick={handleOrder}
          disabled={containsUnpricedItem}
          title={
            containsUnpricedItem
              ? "가격이 등록된 후 주문할 수 있습니다."
              : undefined
          }
        >
          {containsUnpricedItem
            ? "가격 확인 후 주문 가능"
            : "주문하기"}
        </button>
      </div>
      </div>

      {showOrderModal && (
        <div
          className="modal-overlay"
          onClick={() => setShowOrderModal(false)}
        >
          <div
            className="modal order-start-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="modal__header">
              <h2>주문을 계속하시겠어요?</h2>

              <button
                className="modal__close"
                onClick={() => setShowOrderModal(false)}
                aria-label="닫기"
              >
                ✕
              </button>
            </div>

            <div className="order-start-modal__body">
              <button
                className="order-start-modal__option btn btn--primary btn--full"
                onClick={() =>
                  navigate("/login", {
                    state: { from: "/checkout" },
                  })
                }
              >
                <span className="order-start-modal__option-title">
                  로그인하여 주문
                </span>
                <span className="order-start-modal__option-desc">
                  포인트·쿠폰 사용, 주문 내역 관리
                </span>
              </button>

              <button
                className="order-start-modal__option btn btn--outline btn--full"
                onClick={() => {
                  setShowOrderModal(false);
                  navigate("/checkout");
                }}
              >
                <span className="order-start-modal__option-title">
                  비회원으로 주문
                </span>
                <span className="order-start-modal__option-desc">
                  주문번호 + 전화번호로 조회 가능
                </span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
