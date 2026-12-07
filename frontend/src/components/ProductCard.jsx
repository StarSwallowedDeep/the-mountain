import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

const BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

// 스타일 단위 품절 여부: 모든 SKU가 품절이거나 단종이면 true
function isSoldOut(product) {
  const skus = product.skus || [];

  if (skus.length === 0) return false;

  return skus.every(
    (sku) =>
      sku.statusCode === "품절" ||
      sku.statusCode === "단종"
  );
}

function isDiscontinued(product) {
  const skus = product.skus || [];

  if (skus.length === 0) return false;

  return skus.every(
    (sku) => sku.statusCode === "단종"
  );
}

function formatPrice(price) {
  const value = Number(price);

  if (!Number.isFinite(value) || value <= 0) {
    return "가격 준비중";
  }

  return `${value.toLocaleString("ko-KR")}원`;
}

export default function ProductCard({ product }) {
  const soldOut = isSoldOut(product);
  const discontinued = isDiscontinued(product);

  const [reviewSummary, setReviewSummary] = useState(null);

  // 상품별 실제 리뷰 및 평균 별점 조회
  useEffect(() => {
    let active = true;

    setReviewSummary(null);

    async function loadReviewSummary() {
      try {
        const res = await fetch(
          `${BASE_URL}/reviews?productId=${encodeURIComponent(product.id)}`
        );

        if (!res.ok) return;

        const data = await res.json();
        const reviewRows = Array.isArray(data) ? data : [];

        const reviewCount = reviewRows.length;

        const averageRating =
          reviewCount > 0
            ? reviewRows.reduce(
                (sum, review) =>
                  sum + Number(review.rating || 0),
                0
              ) / reviewCount
            : 0;

        if (active) {
          setReviewSummary({
            reviewCount,
            averageRating,
          });
        }
      } catch (error) {
        console.error(
          "상품 리뷰 정보 조회 실패:",
          product.id,
          error
        );
      }
    }

    if (product.id) {
      loadReviewSummary();
    }

    return () => {
      active = false;
    };
  }, [product.id]);

  const regularPrice = Number(
    product.regularPrice ?? product.price ?? 0
  );

  const finalPrice = Number(
    product.finalPrice ?? regularPrice
  );

  const hasValidPrices =
    Number.isFinite(regularPrice) &&
    Number.isFinite(finalPrice) &&
    regularPrice > 0 &&
    finalPrice > 0;

  const hasDiscount =
    hasValidPrices &&
    finalPrice < regularPrice;

  const calculatedDiscount = hasDiscount
    ? Math.round((1 - finalPrice / regularPrice) * 100)
    : 0;

  const discount = hasDiscount
    ? Number(product.discount) > 0
      ? Number(product.discount)
      : calculatedDiscount
    : 0;

  return (
    <Link
      to={`/products/${product.id}`}
      className={`product-card${
        soldOut ? " product-card--sold-out" : ""
      }`}
    >
      <div className="product-card__image-wrap">
        <img
          src={product.image}
          alt={product.name}
          loading="lazy"
        />

        {discontinued ? (
          <span className="product-card__badge product-card__badge--discontinued">
            단종
          </span>
        ) : soldOut ? (
          <span className="product-card__badge product-card__badge--sold-out">
            SOLD OUT
          </span>
        ) : hasDiscount ? (
          <span className="product-card__badge">
            {discount}%
          </span>
        ) : null}
      </div>

      <div className="product-card__body">
        <p className="product-card__category">
          {product.category?.name || "기타"}
        </p>

        {product.brandName && (
          <p className="product-card__brand">{product.brandName}</p>
        )}

        <p className="product-card__name">
          {product.name}
        </p>

        {/* 실제 평균 별점 및 리뷰 수 */}
        {reviewSummary && (
          <div
            className="product-card__review"
            aria-label={`평균 별점 ${
              reviewSummary.averageRating.toFixed(1)
            }점, 리뷰 ${reviewSummary.reviewCount}개`}
            style={{
              display: "flex",
              alignItems: "center",
              gap: 6,
              marginTop: 0,
              marginBottom: 24,
              fontSize: 12,
            }}
          >
            {reviewSummary.reviewCount > 0 ? (
              <>
                <span
                  style={{
                    color: "#C48B36",
                    fontWeight: 600,
                  }}
                >
                  ★ {reviewSummary.averageRating.toFixed(1)}
                </span>

                <span style={{ color: "var(--stone)" }}>
                  (리뷰 {reviewSummary.reviewCount}개)
                </span>
              </>
            ) : (
              <>
                <span
                  style={{
                    color: "var(--stone)",
                    letterSpacing: 1,
                  }}
                >
                  ☆☆☆☆☆
                </span>

                <span style={{ color: "var(--stone)" }}>
                  (리뷰 0개)
                </span>
              </>
            )}
          </div>
        )}

        <div className="product-card__price">
          {!soldOut && hasDiscount && (
            <span className="product-card__discount">
              {discount}%
            </span>
          )}

          <span className="product-card__final">
            {soldOut
              ? "품절"
              : hasValidPrices
                ? formatPrice(finalPrice)
                : "가격 준비중"}
          </span>

          {!soldOut && hasDiscount && (
            <span className="product-card__original">
              {formatPrice(regularPrice)}
            </span>
          )}
        </div>
      </div>
    </Link>
  );
}
