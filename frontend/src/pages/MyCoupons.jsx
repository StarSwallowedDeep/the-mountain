import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import MyPageLayout from "../components/MyPageLayout";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export default function MyCoupons() {
  const { user, apiFetch } = useAuth();

  const [coupons, setCoupons] = useState([]);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (!user) return;
    setIsLoading(true);
    apiFetch(`${BASE_URL}/coupons/my`)
      .then((r) => r.json())
      .then((d) => setCoupons(Array.isArray(d) ? d : []))
      .catch(() => setCoupons([]))
      .finally(() => setIsLoading(false));
  }, []);

  if (!user) return <Navigate to="/login" replace />;

  return (
    <MyPageLayout title="쿠폰함">
      {isLoading && <p className="empty-state">불러오는 중...</p>}
      {!isLoading && coupons.length === 0 && (
        <p className="empty-state">보유한 쿠폰이 없습니다.</p>
      )}

      <div className="coupon-list">
        {coupons.map((c) => {
          const isUsed = c.used === "Y";
          const isExpired = c.expired;
          const inactive = isUsed || isExpired;
          return (
            <div
              key={c.customerCouponId}
              className="coupon-item"
              style={{ opacity: inactive ? 0.45 : 1, position: "relative" }}
            >
              {isUsed && (
                <span style={{
                  position: "absolute", top: 10, right: 12,
                  fontSize: 11, fontWeight: 600, color: "#fff",
                  background: "#888", borderRadius: 4, padding: "2px 8px",
                }}>사용됨</span>
              )}
              {!isUsed && isExpired && (
                <span style={{
                  position: "absolute", top: 10, right: 12,
                  fontSize: 11, fontWeight: 600, color: "#fff",
                  background: "#aaa", borderRadius: 4, padding: "2px 8px",
                }}>기간만료</span>
              )}
              <div className="coupon-item__discount">
                {Number(c.discountValue).toLocaleString()}원
              </div>
              <div className="coupon-item__info">
                <p className="coupon-item__name">{c.couponName}</p>
                <p className="coupon-item__expiry">{c.validTo}까지</p>
              </div>
            </div>
          );
        })}
      </div>
    </MyPageLayout>
  );
}
