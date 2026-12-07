import { useEffect, useState } from "react";
import { Link, Navigate } from "react-router-dom";
import { useCatalog } from "../api/useCatalog";
import { useAuth } from "../context/AuthContext";
import MyPageLayout from "../components/MyPageLayout";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export default function MyReviews() {
  const { user, apiFetch } = useAuth();
  const { products } = useCatalog();
  const [reviews, setReviews] = useState([]);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (!user) return;
    setIsLoading(true);
    apiFetch(`${BASE_URL}/reviews/my`)
      .then((res) => res.json())
      .then((data) => setReviews(Array.isArray(data) ? data : []))
      .catch(() => setReviews([]))
      .finally(() => setIsLoading(false));
  }, [user?.customerId]);

  if (!user) return <Navigate to="/login" replace />;

  async function handleDelete(reviewId) {
    if (!window.confirm("리뷰를 삭제하시겠습니까?")) return;
    try {
      const res = await apiFetch(`${BASE_URL}/reviews/${reviewId}`, { method: "DELETE" });
      if (res.ok) {
        setReviews((prev) => prev.filter((r) => r.reviewId !== reviewId));
      }
    } catch { /* ignore */ }
  }

  return (
    <MyPageLayout title="내가 쓴 리뷰">
      <section className="my-reviews" aria-label="내가 작성한 리뷰 목록">
        {!isLoading && reviews.length > 0 && (
          <div className="my-reviews__intro">
            <div>
              <p className="my-reviews__eyebrow">REVIEW ARCHIVE</p>
              <p className="my-reviews__description">구매 경험과 리뷰를 한곳에서 확인할 수 있어요.</p>
            </div>
            <div className="my-reviews__count" aria-label={`총 ${reviews.length}개 리뷰`}>
              <strong>{reviews.length}</strong>
              <span>REVIEWS</span>
            </div>
          </div>
        )}

        {isLoading && <p className="empty-state my-reviews__state">리뷰를 불러오는 중입니다...</p>}
        {!isLoading && reviews.length === 0 && (
          <div className="my-reviews__empty">
            <span className="my-reviews__empty-icon" aria-hidden="true">☆</span>
            <h3>아직 작성한 리뷰가 없어요</h3>
            <p>구매한 상품의 리뷰를 작성하면 이곳에서 확인할 수 있습니다.</p>
            <Link to="/products" className="btn btn--primary">상품 둘러보기</Link>
          </div>
        )}

        {!isLoading && reviews.length > 0 && (
          <div className="my-reviews__list">
            {reviews.map((r) => {
              const product = products.find((p) =>
                String(p.id) === String(r.productId) || (p.skuIds || []).some((id) => String(id) === String(r.productId))
              );
              const productPath = product ? `/products/${product.id}` : null;
              return (
                <article key={r.reviewId} className="my-review-card">
                  <div className="my-review-card__product">
                    {productPath ? (
                      <Link to={productPath} className="my-review-card__image-link" aria-label={`${product.name} 상세 보기`}>
                        <img className="my-review-card__image" src={product.image} alt={product.name} loading="lazy" />
                      </Link>
                    ) : (
                      <div className="my-review-card__image-link" aria-hidden="true">
                        <img className="my-review-card__image" src={null} alt="" loading="lazy" />
                      </div>
                    )}
                    <div className="my-review-card__product-info">
                      <span className="my-review-card__label">REVIEWED PRODUCT</span>
                      {productPath ? (
                        <Link to={productPath} className="my-review-card__product-name">{product.name}</Link>
                      ) : (
                        <span className="my-review-card__product-name">상품 {r.productId}</span>
                      )}
                      <span className="my-review-card__product-id">상품 번호 {r.productId}</span>
                      {productPath && <Link to={productPath} className="my-review-card__detail-link">상품 상세 보기 <span aria-hidden="true">↗</span></Link>}
                    </div>
                  </div>

                  <div className="my-review-card__body">
                    <div className="my-review-card__meta">
                      <span className="my-review-card__stars" aria-label={`${r.rating}점 만점 5점`}>
                        {"★".repeat(Math.max(0, Math.min(5, Number(r.rating) || 0)))}{"☆".repeat(5 - Math.max(0, Math.min(5, Number(r.rating) || 0)))}
                      </span>
                      <span className="my-review-card__rating">{r.rating}.0</span>
                      <span className="my-review-card__date">{r.createdDate || "작성일 정보 없음"}</span>
                    </div>
                    <p className="my-review-card__content">{r.content}</p>
                    <div className="my-review-card__actions">
                      {productPath && <Link to={productPath} className="btn btn--outline btn--small">리뷰 보기</Link>}
                      <button
                        type="button"
                        className="my-review-card__delete"
                        onClick={() => handleDelete(r.reviewId)}
                      >삭제</button>
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </section>
    </MyPageLayout>
  );
}
