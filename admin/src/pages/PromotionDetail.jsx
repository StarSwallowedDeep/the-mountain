import { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import TableApiInfo from "../components/TableApiInfo";
import {
  getPromotion,
  getPromotionProducts,
  addPromotionProduct,
  removePromotionProduct,
} from "../api/promotionApi";

function unwrapObject(result) {
  return result?.data ?? result;
}

function unwrapRows(result) {
  const data = unwrapObject(result);

  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.items)) return data.items;

  return [];
}

function formatPrice(value) {
  if (value == null || value === "") return "—";
  return `${Number(value).toLocaleString("ko-KR")}원`;
}

const TYPE_LABELS = {
  FIXED_PRICE: "상품별 고정 행사 가격",
  PERCENTAGE: "일괄 할인율",
};

export default function PromotionDetail() {
  const { promotionId } = useParams();
  const navigate = useNavigate();

  const [promotion, setPromotion] = useState(null);
  const [products, setProducts] = useState([]);
  const [selectedMasterId, setSelectedMasterId] = useState("");
  const [salePrice, setSalePrice] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");

    try {
      const [promotionResult, productResult] =
        await Promise.all([
          getPromotion(promotionId),
          getPromotionProducts(promotionId),
        ]);

      setPromotion(unwrapObject(promotionResult));
      setProducts(unwrapRows(productResult));
    } catch (err) {
      setError(err.message || "프로모션 정보를 불러오지 못했습니다.");
    } finally {
      setLoading(false);
    }
  }, [promotionId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const registeredMasterIds = useMemo(
    () => new Set(products.map((item) => item.masterProductId)),
    [products]
  );

  async function handleAddProduct(event) {
    event.preventDefault();
    setError("");

    if (!selectedMasterId) {
      setError("등록할 상품을 선택해주세요.");
      return;
    }

    if (registeredMasterIds.has(selectedMasterId)) {
      setError("이미 행사 상품으로 등록된 상품입니다.");
      return;
    }

    if (
      promotion?.promotionType === "FIXED_PRICE" &&
      (!salePrice || Number(salePrice) <= 0)
    ) {
      setError("행사 가격을 입력해주세요.");
      return;
    }

    const payload = {
      masterProductId: selectedMasterId,
      ...(promotion?.promotionType === "FIXED_PRICE"
        ? { salePrice: Number(salePrice) }
        : {}),
    };

    setSubmitting(true);

    try {
      await addPromotionProduct(promotionId, payload);
      setSelectedMasterId("");
      setSalePrice("");
      await loadData();
    } catch (err) {
      setError(err.message || "행사 상품 등록에 실패했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleRemoveProduct(product) {
    const confirmed = window.confirm(
      `${product.productName || product.masterProductId} 상품을 행사에서 제외할까요?`
    );

    if (!confirmed) return;

    setError("");

    try {
      await removePromotionProduct(
        promotionId,
        product.masterProductId
      );
      await loadData();
    } catch (err) {
      setError(err.message || "행사 상품 삭제에 실패했습니다.");
    }
  }

  if (loading) {
    return (
      <div className="data-table-page">
        <p className="data-table-page__loading">
          프로모션 정보를 불러오는 중입니다.
        </p>
      </div>
    );
  }

  if (!promotion) {
    return (
      <div className="data-table-page">
        <h2>프로모션 정보를 찾을 수 없습니다.</h2>
        {error && <p style={{ color: "var(--rust)" }}>{error}</p>}
        <button
          className="btn btn--outline"
          onClick={() => navigate("/events/promotions")}
        >
          목록으로
        </button>
      </div>
    );
  }

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            이벤트·프로모션
          </p>
          <h2>{promotion.promotionName}</h2>
          <TableApiInfo
            table={["dim_promotion", "dim_promotion_product"]}
            api={["/api/promotions", "/api/promotions/{promotionId}/products"]}
            note="프로모션 행사 대상 상품을 관리합니다."
          />
        </div>

        <button
          type="button"
          className="btn btn--outline btn--small"
          onClick={() => navigate("/events/promotions")}
        >
          목록으로
        </button>
      </div>

      <div className="hr-tabs">
        <button type="button" className="is-active">
          행사 상품 관리
        </button>
      </div>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))",
          gap: 12,
          marginBottom: 20,
        }}
      >
        <div className="data-table-wrap" style={{ padding: 14 }}>
          <div style={{ color: "var(--stone)", fontSize: 11 }}>
            할인 방식
          </div>
          <strong>
            {TYPE_LABELS[promotion.promotionType] || promotion.promotionType}
          </strong>
        </div>

        <div className="data-table-wrap" style={{ padding: 14 }}>
          <div style={{ color: "var(--stone)", fontSize: 11 }}>
            할인율
          </div>
          <strong>
            {promotion.promotionType === "PERCENTAGE"
              ? `${promotion.discountRate}%`
              : "상품별 행사 가격"}
          </strong>
        </div>

        <div className="data-table-wrap" style={{ padding: 14 }}>
          <div style={{ color: "var(--stone)", fontSize: 11 }}>
            행사 기간
          </div>
          <strong>
            {promotion.startDate} ~ {promotion.endDate}
          </strong>
        </div>

        <div className="data-table-wrap" style={{ padding: 14 }}>
          <div style={{ color: "var(--stone)", fontSize: 11 }}>
            등록 상품 수
          </div>
          <strong>{products.length}개</strong>
        </div>
      </div>

      <section style={{ marginBottom: 24 }}>
        <div style={{ marginBottom: 12 }}>
          <h3 style={{ fontSize: 15, fontWeight: 700 }}>
            행사 상품 추가
          </h3>
          <p style={{ fontSize: 12, color: "var(--stone)" }}>
            상품 마스터를 선택하여 프로모션 대상에 추가합니다.
          </p>
        </div>

        <div style={{ padding: 16, border: "1px solid #E6E9EC", borderRadius: 12, background: "#fff", overflow: "visible" }}>
          <form
            onSubmit={handleAddProduct}
            style={{
              display: "grid",
              gridTemplateColumns: promotion.promotionType === "FIXED_PRICE"
                ? "minmax(220px, 2fr) minmax(160px, 1fr) auto"
                : "minmax(220px, 2fr) auto",
              gap: 10,
              alignItems: "end",
            }}
          >
            <label className="admin-form__field">
              <span>상품 선택 *</span>
              <SearchableSelect
                value={selectedMasterId}
                source={referenceSource("masterProductId")}
                onChange={(next) => setSelectedMasterId(next)}
                placeholder="상품명 또는 스타일 코드로 검색"
                required
              />
            </label>

            {promotion.promotionType === "FIXED_PRICE" ? (
              <label className="admin-form__field">
                <span>행사 가격 *</span>
                <input
                  type="number"
                  min="1"
                  value={salePrice}
                  onChange={(event) => setSalePrice(event.target.value)}
                  placeholder="행사 가격 입력"
                  required
                />
              </label>
            ) : (
              <button
                type="submit"
                className="btn btn--primary btn--small"
                disabled={submitting}
              >
                {submitting ? "처리 중..." : "상품 추가"}
              </button>
            )}

            {promotion.promotionType === "FIXED_PRICE" && (
              <button
                type="submit"
                className="btn btn--primary btn--small"
                disabled={submitting}
              >
                {submitting ? "처리 중..." : "상품 추가"}
              </button>
            )}
          </form>
        </div>
      </section>

      {error && (
        <p
          role="alert"
          style={{ color: "var(--rust)", fontSize: 13, marginBottom: 12 }}
        >
          {error}
        </p>
      )}

      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: 12,
        }}
      >
        <h3 style={{ fontSize: 15, fontWeight: 700 }}>
          등록된 행사 상품
        </h3>
        <span style={{ fontSize: 12, color: "var(--stone)" }}>
          총 {products.length}개
        </span>
      </div>

      {products.length === 0 ? (
        <p className="data-table-page__loading">
          등록된 행사 상품이 없습니다.
        </p>
      ) : (
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                <th>행사 상품 ID</th>
                <th>상품명</th>
                <th>스타일 코드</th>
                <th>정상가</th>
                <th>행사 가격</th>
                <th>할인율</th>
                <th>관리</th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.promotionProductId}>
                  <td>{product.promotionProductId}</td>
                  <td>
                    <strong>
                      {product.productName || product.masterProductId}
                    </strong>
                  </td>
                  <td>{product.styleCode || "—"}</td>
                  <td>{formatPrice(product.regularPrice)}</td>
                  <td>{formatPrice(product.salePrice)}</td>
                  <td>
                    {product.discountRate == null
                      ? "—"
                      : `${Number(product.discountRate).toLocaleString("ko-KR")}%`}
                  </td>
                  <td>
                    <button
                      type="button"
                      className="btn btn--small"
                      style={{
                        background: "var(--rust)",
                        color: "#fff",
                        border: "none",
                      }}
                      onClick={() => handleRemoveProduct(product)}
                    >
                      제외
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
