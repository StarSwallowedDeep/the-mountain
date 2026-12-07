import { useEffect, useState } from "react";
import { Link, Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCatalog } from "../api/useCatalog";
import MyPageLayout from "../components/MyPageLayout";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export default function MyWishlist() {
  const { user, apiFetch } = useAuth();

  const { products } = useCatalog();
  const [wishIds, setWishIds] = useState([]);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (!user) return;
    setIsLoading(true);
    apiFetch(`${BASE_URL}/wishlist`)
      .then((r) => r.json())
      .then((d) => setWishIds((Array.isArray(d) ? d : []).map((w) => w.productId)))
      .catch(() => setWishIds([]))
      .finally(() => setIsLoading(false));
  }, []);

  async function removeWish(productId) {
    await apiFetch(`${BASE_URL}/wishlist/${productId}`, { method: "POST" });
    setWishIds((prev) => prev.filter((id) => id !== productId));
  }

  const wishProducts = wishIds
    .map((id) => products.find((p) => p.id === id))
    .filter(Boolean);

  if (!user) return <Navigate to="/login" replace />;

  return (
    <MyPageLayout title="찜 목록">

      {isLoading && <p className="empty-state">불러오는 중...</p>}
      {!isLoading && wishIds.length === 0 && (
        <p className="empty-state">찜한 상품이 없습니다.</p>
      )}

      <div className="product-grid product-grid--3">
        {wishProducts.map((p) => (
          <div key={p.id} style={{ position: "relative" }}>
            <Link to={`/products/${p.id}`} className="product-card">
              <div className="product-card__image-wrap">
                <img src={p.image} alt={p.name} loading="lazy" />
                {p.discount > 0 && (
                  <span className="product-card__badge">{p.discount}%</span>
                )}
              </div>
              <div className="product-card__body">
                <p className="product-card__category">{p.category?.name}</p>
                {p.brandName && <p className="product-card__brand">{p.brandName}</p>}
                <p className="product-card__name">{p.name}</p>
                <div className="product-card__price">
                  {p.discount > 0 && (
                    <span className="product-card__discount">{p.discount}%</span>
                  )}
                  <span className="product-card__final">
                    {p.finalPrice > 0 ? `${p.finalPrice.toLocaleString()}원` : "가격 문의"}
                  </span>
                  {p.discount > 0 && (
                    <span className="product-card__original">
                      {p.price.toLocaleString()}원
                    </span>
                  )}
                </div>
              </div>
            </Link>
            <button
              onClick={() => removeWish(p.id)}
              aria-label="찜 해제"
              style={{
                position: "absolute",
                top: 10,
                right: 10,
                background: "rgba(255,255,255,0.85)",
                border: "none",
                borderRadius: "50%",
                width: 34,
                height: 34,
                fontSize: 18,
                cursor: "pointer",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                color: "var(--rust)",
                boxShadow: "0 1px 4px rgba(0,0,0,0.15)",
              }}
            >
              ♥
            </button>
          </div>
        ))}
      </div>
    </MyPageLayout>
  );
}
