import { useLocation, Link } from "react-router-dom";

function formatPrice(value) {
  const amount = Number(value);

  if (!Number.isFinite(amount)) return "확인 불가";

  return `${amount.toLocaleString("ko-KR")}원`;
}

export default function OrderComplete() {
  const location = useLocation();

  const {
    orderId,
    netAmount,
    isGuest,
    email,
  } = location.state || {};

  if (!orderId) {
    return (
      <div className="container page-empty">
        <p>잘못된 접근입니다.</p>
        <Link to="/" className="btn btn--primary">
          홈으로
        </Link>
      </div>
    );
  }

  return (
    <div className="container page-order-complete">
      <div className="order-complete__icon">✓</div>

      <h1>주문이 완료되었습니다</h1>

      <p className="order-complete__sub">
        {isGuest
          ? "비회원 주문이 접수되었습니다. 주문번호를 꼭 메모해두세요."
          : "주문 내역에서 배송 상태를 확인할 수 있습니다."}
      </p>

      <div className="order-complete__card">
        <div className="order-complete__row">
          <span>주문번호</span>
          <strong className="order-complete__order-id">
            {orderId}
          </strong>
        </div>

        {netAmount !== undefined && netAmount !== null && (
          <div className="order-complete__row">
            <span>최종 결제금액</span>
            <strong>{formatPrice(netAmount)}</strong>
          </div>
        )}

        <p
          style={{
            fontSize: 11,
            color: "var(--stone)",
            marginTop: 12,
            lineHeight: 1.6,
          }}
        >
          프로모션 할인, 쿠폰 및 포인트 적용 결과가 반영된 금액입니다.
        </p>

        {isGuest && email && (
          <div className="order-complete__notice">
            주문 조회: <strong>주문번호 + {email}</strong>
            <br />
            <Link
              to="/orders"
              className="order-complete__lookup-link"
            >
              지금 주문 조회하기 →
            </Link>
          </div>
        )}
      </div>

      <div className="order-complete__actions">
        {!isGuest && (
          <Link to="/orders" className="btn btn--outline">
            주문 내역 보기
          </Link>
        )}

        <Link to="/" className="btn btn--primary">
          쇼핑 계속하기
        </Link>
      </div>
    </div>
  );
}
