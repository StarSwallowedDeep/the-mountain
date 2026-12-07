import { useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCatalog } from "../api/useCatalog";
import ClaimModal from "../components/ClaimModal";

const BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function formatPrice(value) {
  const amount = Number(value || 0);
  return `${amount.toLocaleString("ko-KR")}원`;
}

function formatOrderDateTime(value) {
  if (!value) return "";

  const match = String(value).match(
    /^(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2})/
  );

  return match ? `${match[1]} ${match[2]}` : String(value);
}

const RETURN_STATUS_LABELS = {
  접수: "반품접수",
  수거중: "수거중",
  검수대기: "검수대기",
  완료: "반품완료",
  불량: "반품완료(불량 판정)",
};

const EXCHANGE_STATUS_LABELS = {
  접수: "교환접수",
  수거중: "수거중",
  검수대기: "검수대기",
  교환상품준비중: "교환상품준비중",
  교환상품배송중: "교환상품배송중",
  교환완료: "교환완료",
  거절: "교환거절",
};

export default function Orders() {
  const location = useLocation();

  const justOrdered = location.state?.justOrdered;
  const newOrderId = location.state?.orderId;
  const isGuestOrder = location.state?.isGuest;
  const guestEmail = location.state?.email;

  const { user, apiFetch } = useAuth();
  const { products } = useCatalog();

  const [orders, setOrders] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [claimOrder, setClaimOrder] = useState(null);

  const [lookupOrderId, setLookupOrderId] = useState(newOrderId || "");
  const [lookupEmail, setLookupEmail] = useState(guestEmail || "");
  const [lookupError, setLookupError] = useState("");

  useEffect(() => {
    if (!user?.customerId) return;

    let active = true;

    const loadOrders = async () => {
      setIsLoading(true);

      try {
        const res = await apiFetch(
          `${BASE_URL}/orders?customerId=${encodeURIComponent(
            user.customerId
          )}`
        );

        if (!res.ok) {
          throw new Error("주문 내역을 불러오지 못했습니다.");
        }

        const data = await res.json();
        const orderList = Array.isArray(data) ? data : [];

        if (active) {
          setOrders(orderList);
        }
      } catch (error) {
        console.error("주문 내역 조회 실패", error);
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    loadOrders();

    return () => {
      active = false;
    };
  }, [user?.customerId]);

  useEffect(() => {
    if (isGuestOrder && newOrderId && guestEmail) {
      fetchGuestOrder(newOrderId, guestEmail);
    }
  }, []);

  useEffect(() => {
    if (
      user?.customerId ||
      !lookupOrderId ||
      !lookupEmail ||
      orders.length === 0
    ) {
      return;
    }

    let active = true;

    const refreshGuestOrder = async () => {
      try {
        const res = await fetch(
          `${BASE_URL}/orders/guest?orderId=${encodeURIComponent(
            lookupOrderId
          )}&email=${encodeURIComponent(lookupEmail)}`
        );

        if (!res.ok) return;

        const data = await res.json();

        if (active) {
          setOrders([data]);
        }
      } catch {
        // 다음 조회 주기에서 다시 시도한다.
      }
    };

    const timer = window.setInterval(refreshGuestOrder, 10000);

    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, [user?.customerId, lookupOrderId, lookupEmail, orders.length]);

  async function fetchGuestOrder(orderId, phone) {
    setIsLoading(true);
    setLookupError("");

    try {
      const res = await fetch(
        `${BASE_URL}/orders/guest?orderId=${encodeURIComponent(
          orderId
        )}&email=${encodeURIComponent(phone)}`
      );

      const data = await res.json();

      if (!res.ok) {
        setLookupError(data.message || "주문 정보를 찾을 수 없습니다.");
        setOrders([]);
        return;
      }

      setOrders([data]);
    } catch {
      setLookupError("조회 중 오류가 발생했습니다.");
    } finally {
      setIsLoading(false);
    }
  }

  function handleGuestLookup(e) {
    e.preventDefault();

    if (!lookupOrderId || !lookupEmail) return;

    fetchGuestOrder(lookupOrderId, lookupEmail);
  }

  function handleClaimSuccess(result) {
    setClaimOrder(null);

    setOrders((prev) =>
      prev.map((order) =>
        order.orderId === claimOrder.orderId
          ? {
              ...order,
              status:
                result.claimType === "취소"
                  ? "취소"
                  : result.claimType === "반품"
                    ? "반품접수"
                    : result.claimType === "교환"
                      ? result.status || "수거중"
                      : order.status,
            }
          : order
      )
    );

    if (user?.customerId) {
      apiFetch(
        `${BASE_URL}/orders?customerId=${encodeURIComponent(
          user.customerId
        )}`
      )
        .then((res) => (res.ok ? res.json() : null))
        .then(async (data) => {
          if (Array.isArray(data)) {
            setOrders(data);
          }
        })
        .catch(() => {});
    } else if (claimOrder && lookupEmail) {
      fetchGuestOrder(claimOrder.orderId, lookupEmail);
    }

    alert(result.message);
  }

  function getClaimButtonLabel(status) {
    if (status === "결제완료") return "주문 취소";

    if (
      status === "배송완료" ||
      status === "교환완료"
    ) {
      return "교환/반품 신청";
    }

    return null;
  }

  function getOrderDisplayStatus(order) {
    // 배송완료로 돌아온 주문(일부 품목만 반품 완료)은 지난 클레임이 아니라 주문 상태를 그대로 보여 준다.
    if (order.status === "구매확정" || order.status === "배송완료") {
      return order.status;
    }

    const returns = order.returns || [];

    if (returns.length > 0) {
      const statuses = [
        ...new Set(
          returns.map((ret) => ret.status).filter(Boolean)
        ),
      ];

      if (statuses.length === 1) {
        return RETURN_STATUS_LABELS[statuses[0]] || statuses[0];
      }

      if (
        statuses.every(
          (status) => status === "완료" || status === "불량"
        )
      ) {
        return "반품완료";
      }

      return "반품 진행 중";
    }

    const exchanges = order.exchanges || [];

    if (exchanges.length > 0) {
      const statuses = exchanges.map(
        (exchange) => exchange.status || "수거중"
      );

      if (statuses.every((status) => status === "교환완료")) {
        return "교환완료";
      }

      if (statuses.every((status) => status === "거절")) {
        return "교환거절";
      }

      const orderStatus = [
        "수거중",
        "검수대기",
        "교환상품준비중",
        "교환상품배송중",
      ].find((status) => statuses.includes(status));

      return (
        orderStatus ||
        EXCHANGE_STATUS_LABELS[statuses[0]] ||
        order.status
      );
    }

    return order.status;
  }

  function getStatusNote(status) {
    const notes = {
      배송중: "배송 중에는 취소/반품 신청이 불가합니다.",
      취소: "취소 완료",
      반품접수: "반품 접수 완료 · 수거 대기 중",
      접수: "반품 접수 완료 · 수거 대기 중",
      수거중: "상품 회수 진행 중입니다. 회수 완료 후 검수가 진행됩니다.",
      검수대기: "회수 상품 검수 대기 중입니다.",
      반품완료: "반품 및 환불 처리 완료",
      완료: "반품 및 환불 처리 완료",
      "반품완료(불량 판정)": "불량 판정 완료 · 환불 처리 완료",
      불량: "불량 판정 완료 · 환불 처리 완료",
      "반품 진행 중": "선택한 상품의 반품 회수 및 검수가 진행 중입니다.",
      교환접수: "교환 신청이 접수되어 수거가 진행 중입니다.",
      교환상품준비중: "회수 상품 검수가 완료되어 교환 상품 출고를 준비 중입니다.",
      교환상품배송중: "교환 상품 배송 중에는 취소/반품/교환 신청이 불가합니다.",
      교환완료: "교환 상품 배송이 완료되었습니다.",
      교환거절: "교환 신청이 거절되었습니다. 고객센터에 문의해 주세요.",
      거절: "교환 신청이 거절되었습니다. 고객센터에 문의해 주세요.",
      구매확정: "구매 확정됨",
    };

    return notes[status] || null;
  }

  function getReviewProductId(order) {
    const completedExchange = (order.exchanges || [])
      .filter(
        (exchange) =>
          exchange.status === "교환완료" &&
          exchange.newProductId
      )
      .sort(
        (a, b) =>
          Number(b.exchangeId || 0) -
          Number(a.exchangeId || 0)
      )[0];

    return (
      completedExchange?.newProductId ||
      (order.items || []).find((it) => it.reviewable !== false)?.productId ||
      ""
    );
  }

  function canWriteReview(order) {
    return (
      (order.exchanges || []).some(
        (e) => e.status === "교환완료" && e.newProductId
      ) || (order.items || []).some((it) => it.reviewable !== false)
    );
  }

  function optionText(color, size) {
    return [color, size].filter(Boolean).join(" / ");
  }

  function findCatalogProduct(productId) {
    if (!productId) return null;

    return (
      products.find(
        (product) =>
          String(product.id) === String(productId) ||
          (product.skuIds || []).some(
            (id) => String(id) === String(productId)
          )
      ) || null
    );
  }

  async function handleConfirm(orderId) {
    if (
      !window.confirm(
        "구매확정하시겠습니까? 확정 후에는 반품/교환이 불가합니다."
      )
    ) {
      return;
    }

    try {
      const res = await apiFetch(
        `${BASE_URL}/orders/${orderId}/confirm`,
        { method: "POST" }
      );

      if (res.ok) {
        setOrders((prev) =>
          prev.map((order) =>
            order.orderId === orderId
              ? { ...order, status: "구매확정" }
              : order
          )
        );
      }
    } catch {
      // 오류 발생 시 화면 상태를 유지한다.
    }
  }

  return (
    <div className="container page-orders">
      <h1>주문 내역</h1>

      {justOrdered && (
        <p className="order-success">
          주문이 완료됐습니다.
          {isGuestOrder
            ? " 주문번호를 메모해두세요."
            : " 배송 준비가 시작되면 알려드릴게요."}
        </p>
      )}

      {!user && (
        <form
          onSubmit={handleGuestLookup}
          className="guest-lookup-form"
        >
          <h2>비회원 주문 조회</h2>

          <div className="guest-lookup-form__fields">
            <label>
              주문번호
              <input
                value={lookupOrderId}
                onChange={(e) =>
                  setLookupOrderId(e.target.value)
                }
                placeholder="ORD..."
                required
              />
            </label>

            <label>
              이메일
              <input
                value={lookupEmail}
                onChange={(e) =>
                  setLookupEmail(e.target.value)
                }
                placeholder="example@email.com"
                required
              />
            </label>
          </div>

          {lookupError && (
            <p className="form-error">{lookupError}</p>
          )}

          <button
            type="submit"
            className="btn btn--primary btn--small"
          >
            조회
          </button>
        </form>
      )}

      {isLoading && (
        <p className="empty-state">불러오는 중...</p>
      )}

      {!isLoading &&
        !user &&
        orders.length === 0 &&
        !justOrdered && (
          <p className="empty-state">
            주문번호와 이메일을 입력해 주문을 조회하세요.
          </p>
        )}

      {!isLoading && user && orders.length === 0 && (
        <p className="empty-state">주문 내역이 없습니다.</p>
      )}

      <div className="order-list">
        {orders.map((order) => {
          const claimLabel = getClaimButtonLabel(order.status);
          const displayStatus = getOrderDisplayStatus(order);

          return (
            <div key={order.orderId} className="order-card">
              <div className="order-card__head">
                <span>
                  {formatOrderDateTime(order.orderDate)}
                </span>

                <span className="order-card__status">
                  {displayStatus}
                </span>
              </div>

              <div className="order-card__id">
                주문번호: {order.orderId}
              </div>

              {(order.returns || []).length > 0 && (
                <div
                  className="order-card__return-progress"
                  style={{
                    margin: "8px 0",
                    padding: "10px 12px",
                    background: "#f7f7f7",
                    borderRadius: 6,
                    fontSize: 13,
                  }}
                >
                  <strong>반품 진행 상태</strong>

                  {(order.returns || []).map((ret) => {
                    const item = (order.items || []).find(
                      (it) =>
                        String(it.orderItemSeq) ===
                        String(ret.orderItemSeq)
                    );

                    const itemName =
                      item?.productName ||
                      item?.productId ||
                      `주문 품목 #${ret.orderItemSeq}`;

                    const statusLabel =
                      RETURN_STATUS_LABELS[ret.status] ||
                      ret.status ||
                      "상태 확인 중";

                    return (
                      <div
                        key={ret.returnId}
                        style={{ marginTop: 5 }}
                      >
                        {itemName}
                        {optionText(item?.color, item?.size) &&
                          ` (${optionText(item?.color, item?.size)})`}{" "}
                        · {ret.qty}개 —{" "}
                        <strong>{statusLabel}</strong>
                      </div>
                    );
                  })}
                </div>
              )}

              {(order.exchanges || []).length > 0 && (
                <div
                  className="order-card__exchange-progress"
                  style={{
                    margin: "8px 0",
                    padding: "10px 12px",
                    background: "#f7f7f7",
                    borderRadius: 6,
                    fontSize: 13,
                  }}
                >
                  <strong>교환 진행 상태</strong>

                  {(order.exchanges || []).map((exchange) => {
                    const item = (order.items || []).find(
                      (it) =>
                        String(it.orderItemSeq) ===
                        String(exchange.orderItemSeq)
                    );

                    const itemName =
                      item?.productName ||
                      item?.productId ||
                      `주문 품목 #${exchange.orderItemSeq}`;

                    const statusLabel =
                      EXCHANGE_STATUS_LABELS[exchange.status] ||
                      exchange.status ||
                      "상태 확인 중";

                    return (
                      <div
                        key={exchange.exchangeId}
                        style={{ marginTop: 5 }}
                      >
                        {itemName}
                        {optionText(item?.color, item?.size) &&
                          ` (${optionText(item?.color, item?.size)}`}
                        {optionText(exchange.newColor, exchange.newSize) &&
                          optionText(exchange.newColor, exchange.newSize) !==
                            optionText(item?.color, item?.size) &&
                          ` → ${optionText(exchange.newColor, exchange.newSize)}`}
                        {optionText(item?.color, item?.size) && ")"}{" "}
                        · {exchange.qty ?? item?.qty ?? 1}개 —{" "}
                        <strong>{statusLabel}</strong>
                      </div>
                    );
                  })}
                </div>
              )}

              {(order.items || []).map((item, index) => {
                const product = findCatalogProduct(item.productId);

                const unitPrice = Number(item.unitPrice || 0);

                const regularUnitPrice = Number(
                  item.regularUnitPrice ?? item.unitPrice ?? 0
                );

                const promotionDiscountAmount = Number(
                  item.promotionDiscountAmount || 0
                );

                const hasPromotionDiscount =
                  promotionDiscountAmount > 0;

                const qty = Number(item.qty || 0);

                const amount = Number(
                  item.amount ?? unitPrice * qty
                );

                const itemInfo = (
                  <div className="order-card__item-info">
                    {item.brandName && (
                      <p className="product-card__brand">{item.brandName}</p>
                    )}
                    <p className="order-card__name">
                      {item.productName || item.productId}
                    </p>

                    <p className="order-card__option">
                      {optionText(item.color, item.size)} · {qty}개
                      {Number(item.returnedQty) > 0 &&
                        ` (반품 ${item.returnedQty}개)`}
                    </p>

                    {hasPromotionDiscount && (
                      <>
                        <p
                          className="order-card__price"
                          style={{
                            fontSize: 13,
                            color: "var(--stone)",
                          }}
                        >
                          할인 전 단가:{" "}
                          <del>{formatPrice(regularUnitPrice)}</del>
                        </p>

                        <p
                          className="order-card__discount"
                          style={{
                            fontSize: 13,
                            marginTop: 3,
                          }}
                        >
                          프로모션 할인: -
                          {formatPrice(promotionDiscountAmount)}
                        </p>
                      </>
                    )}

                    <p className="order-card__price">
                      주문 당시 적용 단가: {formatPrice(unitPrice)}
                    </p>

                    <p
                      style={{
                        fontSize: 12,
                        color: "var(--stone)",
                        marginTop: 3,
                      }}
                    >
                      상품 합계: {formatPrice(amount)}
                    </p>

                    {product && (
                      <span className="order-card__go order-card__go--inline">
                        상품 보기{" "}
                        <span aria-hidden="true">↗</span>
                      </span>
                    )}
                  </div>
                );

                return product ? (
                  <Link
                    key={item.orderItemSeq ?? index}
                    to={`/products/${product.id}`}
                    className="order-card__item"
                  >
                    {product.image && (
                      <img
                        src={product.image}
                        alt=""
                        loading="lazy"
                      />
                    )}

                    {itemInfo}

                    <span className="order-card__go order-card__go--side">
                      상품 보기{" "}
                      <span aria-hidden="true">↗</span>
                    </span>
                  </Link>
                ) : (
                  <div
                    key={item.orderItemSeq ?? index}
                    className="order-card__item"
                  >
                    {itemInfo}
                  </div>
                );
              })}

              <div className="order-card__foot">
                <div className="order-card__price-summary">
                  {Number(order.shippingFee) > 0 && (
                    <span>
                      배송비 +{formatPrice(order.shippingFee)}
                    </span>
                  )}

                  {Number(order.couponAmount) > 0 && (
                    <span className="order-card__discount">
                      쿠폰 -{formatPrice(order.couponAmount)}
                    </span>
                  )}

                  {Number(order.pointAmount) > 0 && (
                    <span className="order-card__discount">
                      포인트 -
                      {Number(order.pointAmount).toLocaleString("ko-KR")}P
                    </span>
                  )}

                  <strong>
                    주문 결제금액 {formatPrice(order.netAmount)}
                  </strong>

                  {Number(order.refundedAmount) > 0 && (
                    <>
                      <span className="order-card__discount">
                        환불 -{formatPrice(order.refundedAmount)}
                      </span>
                      <strong>
                        최종 결제금액 {formatPrice(order.finalAmount)}
                      </strong>
                    </>
                  )}
                </div>

                <div
                  style={{
                    display: "flex",
                    gap: 8,
                    alignItems: "center",
                  }}
                >
                  {(order.status === "배송완료" ||
                    order.status === "구매확정" ||
                    order.status === "교환완료") &&
                    user &&
                    canWriteReview(order) && (
                      <Link
                        to={`/products/${getReviewProductId(order)}`}
                        className="btn btn--outline btn--small"
                        style={{ fontSize: 12 }}
                      >
                        리뷰 작성
                      </Link>
                    )}

                  {user && (order.status === "배송완료" ||
                    order.status === "교환완료") && (
                    <button
                      className="btn btn--primary btn--small"
                      onClick={() => handleConfirm(order.orderId)}
                    >
                      구매확정
                    </button>
                  )}

                  {claimLabel ? (
                    <button
                      className="btn btn--outline btn--small"
                      onClick={() => setClaimOrder(order)}
                    >
                      {claimLabel}
                    </button>
                  ) : (
                    <span className="order-card__claim-note">
                      {getStatusNote(displayStatus)}
                    </span>
                  )}
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {claimOrder && (
        <ClaimModal
          order={claimOrder}
          onClose={() => setClaimOrder(null)}
          onSuccess={handleClaimSuccess}
        />
      )}
    </div>
  );
}
