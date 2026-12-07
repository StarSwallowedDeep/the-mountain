import { kstNow } from "../utils/kstDate";
import { useEffect, useState } from "react";
import { Link, useParams, useNavigate } from "react-router-dom";
import { useCatalog } from "../api/useCatalog";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
const DEFAULT_COLORS = ["블랙", "카키", "네이비"];

function formatPrice(value) {
  return `${Number(value).toLocaleString("ko-KR")}원`;
}

export default function ProductDetail() {
  const { id } = useParams();
  const { products, categoryRows, loading } = useCatalog();

  if (loading) {
    return <div className="container"><p className="empty-state">불러오는 중...</p></div>;
  }

  const product = products.find(
    (p) => p.id === id || (p.skuIds || []).includes(id)
  ) || products[0];

  if (!product) {
    return <div className="container"><p className="empty-state">상품이 없습니다.</p></div>;
  }

  return <ProductDetailView key={product.id} product={product} categoryRows={categoryRows} />;
}

function ProductDetailView({ product, categoryRows }) {
  const { addItem } = useCart();
  const { user, apiFetch } = useAuth();
  const navigate = useNavigate();

  const COLORS = product.colors && product.colors.length
    ? product.colors
    : DEFAULT_COLORS;

  const sizes = product.sizes && product.sizes.length
    ? product.sizes
    : ["FREE"];

  // 정상 판매가격
  const regularPrice = Number(
    product.regularPrice ?? product.price ?? product.finalPrice ?? 0
  );

  // 실제 적용 판매가격
  const finalPrice = Number(
    product.finalPrice ?? regularPrice
  );

  // 실제 프로모션이 적용된 경우에만 할인 표시
  const hasPrice =
    Number.isFinite(finalPrice) && finalPrice > 0;

  const hasPromotion =
    Boolean(product.promotion) &&
    Number.isFinite(regularPrice) &&
    regularPrice > finalPrice &&
    hasPrice;

  const discount = hasPromotion
    ? (
        Number(product.discount) > 0
          ? Number(product.discount)
          : Math.round((1 - finalPrice / regularPrice) * 100)
      )
    : 0;

  const [reviews, setReviews] = useState([]);
  const [color, setColor] = useState(product.color || COLORS[0]);
  const [size, setSize] = useState("");
  const [qty, setQty] = useState(1);
  const [tab, setTab] = useState("detail");
  const [toast, setToast] = useState("");
  const [wished, setWished] = useState(false);

  const [showWriteForm, setShowWriteForm] = useState(false);
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewContent, setReviewContent] = useState("");
  const [reviewError, setReviewError] = useState("");
  const [reviewSubmitting, setReviewSubmitting] = useState(false);

  useEffect(() => {
    fetchReviews();

    if (user) {
      apiFetch(`${BASE_URL}/wishlist/${product.id}`)
        .then((r) => r.json())
        .then((d) => setWished(d.wished))
        .catch(() => {});
    }

    const sessionId = sessionStorage.getItem("tm-session-id") || "UNKNOWN";
    const customerId = user?.customerId || null;
    const now = kstNow();

    fetch(`${BASE_URL}/fact-product-view`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        sessionId,
        customerId,
        productId: product.id,
        viewedAt: now,
        createdAt: now,
        updatedAt: now,
      }),
    }).catch(() => {});
  }, [product.id]);

  async function fetchReviews() {
    try {
      const res = await fetch(
        `${BASE_URL}/reviews?productId=${product.id}`
      );

      if (res.ok) {
        const data = await res.json();
        setReviews(Array.isArray(data) ? data : []);
      }
    } catch {
      setReviews([]);
    }
  }

  const reviewCount = reviews.length;

  const detailItems = [
    product.material ? `소재: ${product.material}` : null,
    product.manufacturingCountry
      ? `제조국: ${product.manufacturingCountry}`
      : null,
    product.careMethod ? `세탁방법: ${product.careMethod}` : null,
  ].filter(Boolean);

  const avgRating = reviewCount > 0
    ? (
        reviews.reduce((a, r) => a + r.rating, 0) / reviewCount
      ).toFixed(1)
    : product.rating || "0.0";

  function skuStatus(targetColor, targetSize) {
    const sku = (product.skus || []).find(
      (s) => s.color === targetColor && s.size === targetSize
    );

    return sku ? sku.statusCode : null;
  }

  const selectedSkuStatus = size
    ? skuStatus(color, size)
    : null;

  const isSkuSoldOut = selectedSkuStatus === "품절";
  const isSkuDiscontinued = selectedSkuStatus === "단종";
  const isBlocked = isSkuSoldOut || isSkuDiscontinued;

  async function toggleWish() {
    if (!user) {
      setToast("로그인 후 이용해주세요.");
      setTimeout(() => setToast(""), 2000);
      return;
    }

    try {
      const res = await apiFetch(
        `${BASE_URL}/wishlist/${product.id}`,
        { method: "POST" }
      );

      const data = await res.json();

      if (res.ok) {
        setWished(data.wished);
        setToast(data.message);
        setTimeout(() => setToast(""), 2000);
      }
    } catch {
      // ignore
    }
  }

  async function handleAdd(goCheckout) {
    if (!hasPrice) {
      setToast("판매 가격이 등록되지 않았습니다. 가격 준비중입니다.");
      setTimeout(() => setToast(""), 2500);
      return;
    }

    if (!size) {
      setToast("사이즈를 선택해주세요.");
      setTimeout(() => setToast(""), 2000);
      return;
    }

    const sku = (product.skus || []).find(
      (s) => s.color === color && s.size === size
    );

    if ((product.skus || []).length > 0 && !sku) {
      setToast("선택하신 색상·사이즈 조합은 판매하지 않습니다.");
      setTimeout(() => setToast(""), 2000);
      return;
    }

    if (sku?.statusCode === "품절") {
      setToast("품절된 상품입니다.");
      setTimeout(() => setToast(""), 2000);
      return;
    }

    if (sku?.statusCode === "단종") {
      setToast("판매가 중단된 상품입니다.");
      setTimeout(() => setToast(""), 2000);
      return;
    }

    const result = await addItem(
      product,
      {
        color,
        size,
        productId: sku ? sku.productId : undefined,
      },
      qty
    );

    if (!result?.ok) {
      setToast(
        result?.message || "장바구니 담기에 실패했습니다."
      );
      setTimeout(() => setToast(""), 2500);
      return;
    }

    if (goCheckout) {
      navigate("/cart");
    } else {
      setToast("장바구니에 담았습니다.");
      setTimeout(() => setToast(""), 2000);
    }
  }

  async function submitReview(e) {
    e.preventDefault();

    if (!reviewContent.trim()) {
      setReviewError("리뷰 내용을 입력해주세요.");
      return;
    }

    setReviewSubmitting(true);
    setReviewError("");

    try {
      const res = await apiFetch(`${BASE_URL}/reviews`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          productId: product.id,
          rating: reviewRating,
          content: reviewContent,
        }),
      });

      const data = await res.json();

      if (!res.ok) {
        setReviewError(data.message);
        return;
      }

      setShowWriteForm(false);
      setReviewContent("");
      setReviewRating(5);

      await fetchReviews();
    } catch {
      setReviewError("오류가 발생했습니다.");
    } finally {
      setReviewSubmitting(false);
    }
  }

  const categoryById = new Map((categoryRows || []).map((r) => [String(r.categoryId), r]));
  const crumbs = [];
  for (let cur = categoryById.get(String(product.categoryId)); cur && crumbs.length < 6;
       cur = cur.parentCategoryId != null ? categoryById.get(String(cur.parentCategoryId)) : null) {
    crumbs.unshift({ id: String(cur.categoryId), name: cur.categoryName });
  }
  if (crumbs.length === 0 && product.category) crumbs.push(product.category);

  return (
    <div className="container page-detail">
      <nav className="breadcrumb" aria-label="경로">
        <Link to="/">홈</Link>
        {crumbs.map((c) => (
          <span key={c.id} className="breadcrumb__item">
            <span>&gt;</span>
            <Link to={`/products?category=${encodeURIComponent(c.id)}`}>{c.name}</Link>
          </span>
        ))}
      </nav>
      <div className="page-detail__gallery">
        <img src={product.image} alt={product.name} />
      </div>

      <div className="page-detail__info">
        <p className="page-detail__category">
          {product.category?.name} · {product.season}
        </p>

        {product.brandName && (
          <p className="page-detail__brand">{product.brandName}</p>
        )}

        <h1 className="page-detail__name">{product.name}</h1>

        <div className="page-detail__rating">
          <span>★ {avgRating}</span>
          <span className="page-detail__review-count">
            리뷰 {reviewCount}개
          </span>
        </div>

        <div className="page-detail__price">
          {hasPromotion && (
            <span className="page-detail__discount">
              {discount}%
            </span>
          )}

          <span className="page-detail__final">
            {hasPrice
              ? formatPrice(finalPrice)
              : "가격 준비중"}
          </span>

          {hasPromotion && (
            <span className="page-detail__original">
              {formatPrice(regularPrice)}
            </span>
          )}
        </div>

        {hasPromotion && product.promotion?.promotionName && (
          <p
            style={{
              fontSize: 12,
              color: "var(--rust)",
              marginTop: 6,
            }}
          >
            {product.promotion.promotionName}
            {product.promotion.endDate && (
              <> · {String(product.promotion.endDate).slice(0, 10)}까지</>
            )}
          </p>
        )}

        <div className="page-detail__option">
          <label>컬러</label>

          <div className="option-pills">
            {COLORS.map((c) => (
              <button
                key={c}
                className={color === c ? "is-active" : ""}
                onClick={() => {
                  setColor(c);
                  setSize("");
                }}
              >
                {c}
              </button>
            ))}
          </div>
        </div>

        <div className="page-detail__option">
          <label>사이즈</label>

          <div className="option-pills">
            {sizes.map((s) => {
              const st = skuStatus(color, s);
              const disabled = st === "품절" || st === "단종";

              return (
                <button
                  key={s}
                  className={`${size === s ? "is-active" : ""}${disabled ? " is-disabled" : ""}`}
                  onClick={() => !disabled && setSize(s)}
                  disabled={disabled}
                  title={
                    st === "품절"
                      ? "품절"
                      : st === "단종"
                        ? "판매 중단"
                        : undefined
                  }
                >
                  {s}
                  {st === "품절"
                    ? " (품절)"
                    : st === "단종"
                      ? " (중단)"
                      : ""}
                </button>
              );
            })}
          </div>
        </div>

        <div className="page-detail__option">
          <label>수량</label>

          <div className="qty-stepper">
            <button
              onClick={() => setQty((q) => Math.max(1, q - 1))}
              aria-label="수량 감소"
            >
              −
            </button>

            <span>{qty}</span>

            <button
              onClick={() => setQty((q) => q + 1)}
              aria-label="수량 증가"
            >
              +
            </button>
          </div>
        </div>

        <div className="page-detail__total">
          총 상품금액{" "}
          <strong>
            {hasPrice
              ? formatPrice(finalPrice * qty)
              : "가격 준비중"}
          </strong>
        </div>

        {isBlocked && size && (
          <p className="page-detail__sold-out-msg">
            {isSkuDiscontinued
              ? "⚠ 판매가 중단된 상품입니다."
              : "⚠ 현재 품절된 상품입니다."}
          </p>
        )}

        <div className="page-detail__actions">
          <button
            className="btn btn--outline"
            onClick={() => handleAdd(false)}
            disabled={!hasPrice || isBlocked}
          >
            장바구니 담기
          </button>

          <button
            className="btn btn--primary"
            onClick={() => handleAdd(true)}
            disabled={!hasPrice || isBlocked}
          >
            {!hasPrice
              ? "가격 준비중"
              : isBlocked
                ? isSkuDiscontinued
                  ? "판매 중단"
                  : "품절"
                : "바로 구매"}
          </button>

          <button
            className={`btn btn--wish${wished ? " is-wished" : ""}`}
            onClick={toggleWish}
            aria-label="찜하기"
          >
            {wished ? "♥" : "♡"}
          </button>
        </div>

        {toast && <p className="toast">{toast}</p>}
      </div>

      <div className="page-detail__tabs container">
        <div className="tabs__head">
          <button
            className={tab === "detail" ? "is-active" : ""}
            onClick={() => setTab("detail")}
          >
            상세정보
          </button>

          <button
            className={tab === "review" ? "is-active" : ""}
            onClick={() => setTab("review")}
          >
            리뷰 ({reviewCount})
          </button>
        </div>

        {tab === "detail" ? (
          <div className="tabs__body">
            {product.detailDescription && (
              <p style={{ whiteSpace: "pre-line" }}>
                {product.detailDescription}
              </p>
            )}

            {detailItems.length > 0 && (
              <ul>
                {detailItems.map((item, index) => (
                  <li key={index}>{item}</li>
                ))}
              </ul>
            )}
          </div>
        ) : (
          <div className="tabs__body">
            {user && !showWriteForm && (
              <div style={{ marginBottom: 24 }}>
                <button
                  className="btn btn--outline btn--small"
                  onClick={() => setShowWriteForm(true)}
                >
                  리뷰 작성
                </button>
              </div>
            )}

            {!user && (
              <p
                style={{
                  fontSize: 13,
                  color: "var(--stone)",
                  marginBottom: 24,
                }}
              >
                구매 후 배송완료 시 리뷰를 작성할 수 있습니다.
              </p>
            )}

            {showWriteForm && (
              <form
                onSubmit={submitReview}
                className="review-write-form"
              >
                <div className="review-write-form__rating">
                  <label>별점</label>

                  <div
                    className="review-rating-stars"
                    role="group"
                    aria-label="리뷰 별점 선택"
                  >
                    {[1, 2, 3, 4, 5].map((r) => (
                      <button
                        type="button"
                        key={r}
                        className={`review-rating-stars__button${r <= reviewRating ? " is-active" : ""}`}
                        aria-label={`${r}점`}
                        aria-pressed={reviewRating === r}
                        onClick={() => setReviewRating(r)}
                      >
                        {r <= reviewRating ? "★" : "☆"}
                      </button>
                    ))}

                    <span className="review-rating-stars__value">
                      {reviewRating}점
                    </span>
                  </div>
                </div>

                <textarea
                  className="review-write-form__textarea"
                  value={reviewContent}
                  onChange={(e) => setReviewContent(e.target.value)}
                  placeholder="구매하신 상품에 대한 리뷰를 작성해주세요."
                  rows={4}
                />

                {reviewError && (
                  <p className="form-error">{reviewError}</p>
                )}

                <div className="review-write-form__actions">
                  <button
                    type="submit"
                    className="btn btn--primary btn--small"
                    disabled={reviewSubmitting}
                  >
                    {reviewSubmitting ? "등록 중…" : "등록"}
                  </button>

                  <button
                    type="button"
                    className="btn btn--outline btn--small"
                    onClick={() => {
                      setShowWriteForm(false);
                      setReviewError("");
                    }}
                  >
                    취소
                  </button>
                </div>
              </form>
            )}

            <div className="review-list">
              {reviews.length === 0 && (
                <p
                  className="empty-state"
                  style={{ padding: "40px 0" }}
                >
                  아직 리뷰가 없습니다.
                </p>
              )}

              {reviews.map((r) => (
                <div key={r.reviewId} className="review-item">
                  <div className="review-item__head">
                    <span>
                      {"★".repeat(r.rating)}
                      {"☆".repeat(5 - r.rating)}
                    </span>

                    <span className="review-item__author">
                      {r.authorName || "고객"}
                    </span>

                    <span className="review-item__date">
                      {r.createdDate}
                    </span>
                  </div>

                  <p>{r.content}</p>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
