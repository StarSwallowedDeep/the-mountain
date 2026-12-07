import { kstNow, kstToday } from "../utils/kstDate";
import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { apiFetch, resolveImageUrl } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import { serverNameOf } from "../config/serverNames";

const MASTER_API = "/product-masters";
const OPTION_API = "/product-options";
const PRODUCT_API = "/admin/products";
const STOCK_API = "/admin/inventory/stock";
const PRICE_API = "/hist-product-price";

function getImageUrl(row) {
  return row?.imageUrl ? resolveImageUrl(row.imageUrl) : null;
}

async function readJson(res) {
  return res.json().catch(() => ({}));
}

function getErrorMessage(data, fallback) {
  return data?.message || data?.detail || data?.error || fallback;
}

function getLocalDateString() {
  return kstToday();
}

function getPreviousDate(dateString) {
  const date = new Date(`${dateString}T00:00:00`);
  date.setDate(date.getDate() - 1);

  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

const TABS = [
  { key: "info", label: "기본정보" },
  { key: "detail", label: "상세정보" },
  { key: "price", label: "가격 이력" },
];

export default function ProductDetail() {
  const { masterProductId } = useParams();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState("info");

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            <button
              onClick={() => navigate("/products/catalog")}
              style={{
                background: "none",
                border: "none",
                cursor: "pointer",
                color: "var(--stone)",
                fontSize: 13,
                padding: 0,
              }}
            >
              ← 상품 목록
            </button>
          </p>
          <h2>상품 상세</h2>
          <TableApiInfo
            table={["dim_product_master", "dim_product_option", "dim_product", "hist_product_price"]}
            api={["/api/product-masters", "/api/product-options", "/api/admin/products", "/api/hist-product-price"]}
            note={`상품 마스터 ID: ${masterProductId}`}
          />
        </div>
      </div>

      <div className="hr-tabs" style={{ marginBottom: 16 }}>
        {TABS.map((t) => (
          <button
            key={t.key}
            className={activeTab === t.key ? "is-active" : ""}
            onClick={() => setActiveTab(t.key)}
          >
            {t.label}
          </button>
        ))}
      </div>

      {activeTab === "info" && (
        <ProductInfoTab
          masterProductId={masterProductId}
          onStockIn={() =>
            navigate(`/inventory/stock-in?masterProductId=${encodeURIComponent(masterProductId)}`)
          }
        />
      )}

      {activeTab === "detail" && (
        <ProductDescriptionTab masterProductId={masterProductId} />
      )}

      {activeTab === "price" && (
        <PriceHistoryTab masterProductId={masterProductId} />
      )}
    </div>
  );
}

function ProductInfoTab({ masterProductId, onStockIn }) {
  const [master, setMaster] = useState(null);
  const [options, setOptions] = useState([]);
  const [stock, setStock] = useState({});
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({});
  const [brandNameView, setBrandNameView] = useState("");
  const [categoryNameView, setCategoryNameView] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");
  const fileRef = useRef(null);

  useEffect(() => {
    loadAll();
  }, [masterProductId]);

  async function loadAll() {
    setLoading(true);

    try {
      const [
        masterRes,
        optionRes,
        stockRes,
      ] = await Promise.all([
        apiFetch(`${MASTER_API}/${masterProductId}`),
        apiFetch(`${OPTION_API}/${masterProductId}`),
        apiFetch(STOCK_API),
      ]);

      if (masterRes.ok) {
        const m = await readJson(masterRes);
        setMaster(m);
        setBrandNameView(m.brandName || "");
        setCategoryNameView(m.categoryPath || m.categoryName || "");
        setForm({
          styleCode: m.styleCode || "",
          productName: m.productName || "",
          season: m.season || "",
          brandLine: m.brandLine || "",
          imageUrl: m.imageUrl || "",
        });
      }

      if (optionRes.ok) {
        const raw = await readJson(optionRes);
        const optList = Array.isArray(raw) ? raw : [];

        let skuMap = {};

        // 이 상품의 옵션(SKU)만 조회한다(전체 SKU를 한꺼번에 받지 않는다).
        const skuIds = optList.map((o) => o.skuProductId).filter(Boolean);
        if (masterRes.ok && skuIds.length > 0) {
          const productRes = await apiFetch(
            `${PRODUCT_API}/by-ids?ids=${skuIds.map(encodeURIComponent).join(",")}`
          );

          if (productRes.ok) {
            const pd = await readJson(productRes);
            (Array.isArray(pd) ? pd : []).forEach((p) => {
              skuMap[p.productId] = p;
            });
          }
        }

        setOptions(
          optList.map((o) => ({
            ...o,
            statusCode: skuMap[o.skuProductId]?.statusCode,
          }))
        );
      }

      if (stockRes.ok) {
        setStock(await readJson(stockRes));
      }
    } catch (e) {
      setError(e.message || "상품 정보를 불러오지 못했습니다.");
    } finally {
      setLoading(false);
    }
  }

  async function uploadImage(skuProductId, file) {
    setUploading(true);

    try {
      const fd = new FormData();
      fd.append("file", file);

      const res = await apiFetch(`/upload/product-image/${skuProductId}`, {
        method: "POST",
        body: fd,
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(
          getErrorMessage(data, "이미지 업로드 실패")
        );
      }

      return data.imageUrl;
    } finally {
      setUploading(false);
    }
  }

  async function handleSave(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      const now = kstNow();
      const file = fileRef.current?.files?.[0];

      const payload = {
        masterProductId,
        styleCode: form.styleCode.trim(),
        productName: form.productName.trim(),
        season: form.season.trim(),
        brandLine: form.brandLine.trim(),
        imageUrl: form.imageUrl || null,
        updatedAt: now,
      };

      const res = await apiFetch(
        `${MASTER_API}/${masterProductId}`,
        {
          method: "PUT",
          body: JSON.stringify(payload),
        }
      );

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "저장 실패"));
      }

      if (file && options[0]?.skuProductId) {
        const imageUrl = await uploadImage(
          options[0].skuProductId,
          file
        );

        if (imageUrl) {
          await apiFetch(
            `${MASTER_API}/${masterProductId}`,
            {
              method: "PUT",
              body: JSON.stringify({
                ...payload,
                imageUrl,
                updatedAt: now,
              }),
            }
          );
        }
      }

      setEditing(false);
      await loadAll();
    } catch (e) {
      setError(e.message || "오류가 발생했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleStatus(option) {
    const next =
      option.statusCode === "단종" ? "판매중" : "단종";

    if (
      !window.confirm(
        `SKU ${option.skuProductId}를 ${
          next === "단종" ? "판매 중단" : "판매 재개"
        }하시겠습니까?`
      )
    ) {
      return;
    }

    const res = await apiFetch(
      `${PRODUCT_API}/${option.skuProductId}/status`,
      {
        method: "PUT",
        body: JSON.stringify({ statusCode: next }),
      }
    );

    if (res.ok) {
      await loadAll();
    } else {
      const d = await readJson(res);
      alert(getErrorMessage(d, "상태 변경 실패"));
    }
  }

  async function handleDeleteImage() {
    if (!window.confirm("상품 이미지를 삭제하시겠습니까?")) {
      return;
    }

    const firstSku = options[0];

    if (firstSku?.skuProductId) {
      const r = await apiFetch(
        `/upload/product-image/${firstSku.skuProductId}`,
        { method: "DELETE" }
      );

      if (!r.ok) {
        alert("이미지 파일 삭제 실패");
        return;
      }
    }

    const now = kstNow();

    await apiFetch(`${MASTER_API}/${masterProductId}`, {
      method: "PUT",
      body: JSON.stringify({
        ...master,
        imageUrl: null,
        updatedAt: now,
      }),
    });

    setForm((p) => ({ ...p, imageUrl: "" }));
    await loadAll();
  }

  if (loading) {
    return (
      <p className="data-table-page__loading">
        불러오는 중…
      </p>
    );
  }

  if (!master) {
    return (
      <p className="data-table-page__loading">
        상품 정보를 찾을 수 없습니다.
      </p>
    );
  }

  const categoryName =
    master.categoryPath || master.categoryName || master.categoryId || "—";

  const brandName = master.brandName || master.brandLine || "—";

  return (
    <div>
      <div
        style={{
          background: "var(--surface)",
          border: "1px solid var(--border)",
          borderRadius: "var(--radius)",
          padding: 20,
          marginBottom: 20,
        }}
      >
        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "flex-start",
            marginBottom: 16,
          }}
        >
          <h3 style={{ margin: 0, fontSize: 15 }}>
            기본정보
          </h3>

          {!editing && (
            <button
              className="btn btn--outline btn--small"
              onClick={() => setEditing(true)}
            >
              수정
            </button>
          )}
        </div>

        {editing ? (
          <form onSubmit={handleSave} className="admin-form">
            <label className="admin-form__field">
              <span>스타일 *</span>
              <SearchableSelect
                value={form.styleCode}
                source={referenceSource("styleCode")}
                onChange={async (next) => {
                  setForm((p) => ({ ...p, styleCode: next, brandLine: "" }));
                  setBrandNameView("");
                  setCategoryNameView("");
                  if (!next) return;
                  // 브랜드·카테고리는 스타일에 있다. 선택한 스타일 한 건과 그 브랜드 한 건만 조회해 채운다.
                  const styleRes = await apiFetch(`/dim-product-style/${encodeURIComponent(next)}`).catch(() => null);
                  const style = styleRes?.ok ? await readJson(styleRes) : null;
                  setBrandNameView(style?.brandName || "");
                  setCategoryNameView(style?.categoryPath || style?.categoryName || "");
                  if (!style?.brandId) return;
                  const brandRes = await apiFetch(`/dim-brand/${encodeURIComponent(style.brandId)}`).catch(() => null);
                  const brand = brandRes?.ok ? await readJson(brandRes) : null;
                  setForm((p) => (p.styleCode === next ? { ...p, brandLine: brand?.brandGroup || "" } : p));
                }}
                placeholder="스타일을 검색하세요"
                required
              />
            </label>

            <label className="admin-form__field">
              <span>브랜드</span>
              <input
                type="text"
                value={brandNameView}
                placeholder="스타일을 선택하면 스타일의 브랜드가 자동으로 정해집니다"
                readOnly
                style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
              />
            </label>

            <label className="admin-form__field">
              <span>상품명 *</span>
              <input
                value={form.productName}
                onChange={(e) =>
                  setForm((p) => ({
                    ...p,
                    productName: e.target.value,
                  }))
                }
                required
              />
            </label>

            <label className="admin-form__field">
              <span>카테고리</span>
              <input
                type="text"
                value={categoryNameView}
                placeholder="스타일을 선택하면 스타일의 카테고리가 자동으로 정해집니다"
                readOnly
                style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
              />
            </label>

            <label className="admin-form__field">
              <span>시즌 *</span>
              <SearchableSelect
                value={form.season == null ? "" : String(form.season)}
                source={referenceSource("seasonId")}
                onChange={(next) => setForm((p) => ({ ...p, season: next }))}
                placeholder="시즌을 검색하세요"
                required
              />
            </label>

            <div className="admin-form__field">
              <span>상품 이미지</span>

              {form.imageUrl && (
                <div
                  style={{
                    display: "flex",
                    alignItems: "center",
                    gap: 10,
                    marginBottom: 8,
                  }}
                >
                  <img
                    src={getImageUrl(form)}
                    alt="현재 이미지"
                    style={{
                      width: 60,
                      height: 60,
                      objectFit: "cover",
                      borderRadius: 6,
                    }}
                  />

                  <button
                    type="button"
                    className="btn btn--small"
                    style={{
                      background: "var(--rust)",
                      color: "#fff",
                      border: "none",
                    }}
                    onClick={handleDeleteImage}
                  >
                    이미지 삭제
                  </button>
                </div>
              )}

              <input
                type="file"
                accept="image/jpeg,image/png,image/webp"
                ref={fileRef}
                style={{ fontSize: 12 }}
              />

              <p style={{ fontSize: 11, color: "#888" }}>
                JPG, PNG, WEBP 지원
              </p>
            </div>

            {error && (
              <p style={{ color: "var(--rust)", fontSize: 13 }}>
                {error}
              </p>
            )}

            <div
              style={{
                display: "flex",
                gap: 8,
                marginTop: 8,
              }}
            >
              <button
                type="button"
                className="btn btn--outline"
                onClick={() => {
                  setEditing(false);
                  setBrandNameView(master?.brandName || "");
                  setCategoryNameView(master?.categoryPath || master?.categoryName || "");
                  setError("");
                }}
              >
                취소
              </button>

              <button
                type="submit"
                className="btn btn--primary"
                disabled={submitting || uploading}
              >
                {submitting || uploading ? "처리 중…" : "저장"}
              </button>
            </div>
          </form>
        ) : (
          <div
            style={{
              display: "grid",
              gridTemplateColumns: "1fr 1fr",
              gap: "10px 24px",
              fontSize: 13,
            }}
          >
            {getImageUrl(master) && (
              <div
                style={{
                  gridColumn: "1 / -1",
                  marginBottom: 8,
                }}
              >
                <img
                  src={getImageUrl(master)}
                  alt=""
                  style={{
                    width: 80,
                    height: 80,
                    objectFit: "cover",
                    borderRadius: 8,
                  }}
                />
              </div>
            )}

            <InfoRow label="상품 ID" value={master.masterProductId} />
            <InfoRow label="스타일" value={serverNameOf(master, "styleCode") ? `${serverNameOf(master, "styleCode")} (${master.styleCode})` : master.styleCode} />
            <InfoRow label="브랜드" value={brandName} />
            <InfoRow label="상품명" value={master.productName} />
            <InfoRow label="카테고리" value={categoryName} />
            <InfoRow label="시즌" value={master.season} />
          </div>
        )}
      </div>

      <div
        style={{
          background: "var(--surface)",
          border: "1px solid var(--border)",
          borderRadius: "var(--radius)",
          padding: 20,
        }}
      >
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 12, marginBottom: 12 }}>
          <h3 style={{ margin: 0, fontSize: 15 }}>
            SKU 목록
          </h3>
          <button
            className="btn btn--outline btn--small"
            onClick={onStockIn}
            disabled={options.length === 0}
          >
            재고 입고
          </button>
        </div>

        {options.length === 0 ? (
          <p style={{ color: "#aaa", fontSize: 13 }}>
            등록된 SKU가 없습니다.
          </p>
        ) : (
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>옵션 ID</th>
                  <th>상품 옵션 코드</th>
                  <th>컬러</th>
                  <th>사이즈</th>
                  <th>판매상태</th>
                  <th>재고</th>
                  <th style={{ width: 90 }}>작업</th>
                </tr>
              </thead>

              <tbody>
                {options.map((opt) => (
                  <tr key={opt.optionId}>
                    <td>{opt.optionId ?? "—"}</td>
                    <td style={{ fontSize: 11, color: "#aaa" }}>
                      {opt.skuProductId}
                    </td>
                    <td>{opt.color}</td>
                    <td>{opt.size}</td>
                    <td>{opt.statusCode || "—"}</td>
                    <td>{stock[opt.skuProductId] ?? 0}</td>
                    <td>
                      <button
                        className="btn btn--outline btn--small"
                        onClick={() => handleStatus(opt)}
                      >
                        {opt.statusCode === "단종"
                          ? "판매재개"
                          : "판매중단"}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

function ProductDescriptionTab({ masterProductId }) {
  const [master, setMaster] = useState(null);
  const [form, setForm] = useState({
    detailDescription: "",
    material: "",
    manufacturingCountry: "",
    careMethod: "",
  });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  useEffect(() => {
    loadMaster();
  }, [masterProductId]);

  async function loadMaster() {
    setLoading(true);
    setError("");
    setNotice("");

    try {
      const res = await apiFetch(`${MASTER_API}/${masterProductId}`);
      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(
          getErrorMessage(data, "상품 상세정보를 불러오지 못했습니다.")
        );
      }

      setMaster(data);
      setForm({
        detailDescription: data.detailDescription || "",
        material: data.material || "",
        manufacturingCountry: data.manufacturingCountry || "",
        careMethod: data.careMethod || "",
      });
    } catch (e) {
      setError(e.message || "상품 상세정보 조회 실패");
    } finally {
      setLoading(false);
    }
  }

  async function handleSave(e) {
    e.preventDefault();

    if (!master) return;

    setSubmitting(true);
    setError("");
    setNotice("");

    try {
      const payload = {
        ...master,
        detailDescription: form.detailDescription,
        material: form.material,
        manufacturingCountry: form.manufacturingCountry,
        careMethod: form.careMethod,
        updatedAt: kstNow(),
      };

      const res = await apiFetch(`${MASTER_API}/${masterProductId}`, {
        method: "PUT",
        body: JSON.stringify(payload),
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(
          getErrorMessage(data, "상품 상세정보 저장에 실패했습니다.")
        );
      }

      setMaster(data);
      setForm({
        detailDescription: data.detailDescription || "",
        material: data.material || "",
        manufacturingCountry: data.manufacturingCountry || "",
        careMethod: data.careMethod || "",
      });
      setNotice("상품 상세정보가 저장되었습니다.");
    } catch (e) {
      setError(e.message || "상품 상세정보 저장 실패");
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <p className="data-table-page__loading">
        불러오는 중…
      </p>
    );
  }

  if (!master) {
    return (
      <p className="data-table-page__loading">
        상품 정보를 찾을 수 없습니다.
      </p>
    );
  }

  return (
    <div
      style={{
        background: "var(--surface)",
        border: "1px solid var(--border)",
        borderRadius: "var(--radius)",
        padding: 20,
      }}
    >
      <div style={{ marginBottom: 16 }}>
        <h3 style={{ margin: "0 0 6px", fontSize: 15 }}>
          상품 상세정보
        </h3>
        <p style={{ margin: 0, fontSize: 12, color: "var(--stone)", lineHeight: 1.6 }}>
          컬러와 사이즈 옵션에 공통으로 적용되는 상품 설명과 정보를 관리합니다.
        </p>
      </div>

      <form onSubmit={handleSave} className="admin-form">
        <label className="admin-form__field">
          <span>상세 설명</span>
          <textarea
            rows={7}
            value={form.detailDescription}
            onChange={(e) =>
              setForm((p) => ({
                ...p,
                detailDescription: e.target.value,
              }))
            }
            placeholder="상품의 특징과 상세 설명을 입력하세요."
            style={{
              width: "100%",
              boxSizing: "border-box",
              padding: 10,
              fontSize: 13,
              lineHeight: 1.6,
              border: "1px solid var(--border)",
              borderRadius: "var(--radius)",
              resize: "vertical",
            }}
          />
        </label>

        <label className="admin-form__field">
          <span>소재</span>
          <input
            value={form.material}
            onChange={(e) =>
              setForm((p) => ({
                ...p,
                material: e.target.value,
              }))
            }
            placeholder="예: 고어텍스 계열 원단 / 구스다운 충전재"
          />
        </label>

        <label className="admin-form__field">
          <span>제조국</span>
          <input
            value={form.manufacturingCountry}
            onChange={(e) =>
              setForm((p) => ({
                ...p,
                manufacturingCountry: e.target.value,
              }))
            }
            placeholder="예: 베트남"
          />
        </label>

        <label className="admin-form__field">
          <span>세탁방법</span>
          <input
            value={form.careMethod}
            onChange={(e) =>
              setForm((p) => ({
                ...p,
                careMethod: e.target.value,
              }))
            }
            placeholder="예: 드라이클리닝 권장"
          />
        </label>

        {error && (
          <p role="alert" style={{ color: "var(--rust)", fontSize: 13 }}>
            {error}
          </p>
        )}

        {notice && (
          <p role="status" style={{ color: "#2a9d4e", fontSize: 13 }}>
            {notice}
          </p>
        )}

        <div
          style={{
            display: "flex",
            justifyContent: "flex-end",
            gap: 8,
            marginTop: 8,
          }}
        >
          <button
            type="button"
            className="btn btn--outline"
            onClick={loadMaster}
            disabled={submitting}
          >
            변경 취소
          </button>
          <button
            type="submit"
            className="btn btn--primary"
            disabled={submitting}
          >
            {submitting ? "저장 중…" : "저장"}
          </button>
        </div>
      </form>
    </div>
  );
}

function InfoRow({ label, value }) {
  return (
    <div>
      <span
        style={{
          color: "var(--stone)",
          display: "block",
          fontSize: 11,
          marginBottom: 2,
        }}
      >
        {label}
      </span>

      <span style={{ fontWeight: 500 }}>
        {value || "—"}
      </span>
    </div>
  );
}

function PriceHistoryTab({ masterProductId }) {
  const [prices, setPrices] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  useEffect(() => {
    loadPrices();
  }, [masterProductId]);

  async function loadPrices() {
    setLoading(true);

    try {
      const res = await apiFetch(
        `${PRICE_API}/by-product/${masterProductId}`
      );

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(
          getErrorMessage(data, "가격 이력을 불러오지 못했습니다.")
        );
      }

      const list = Array.isArray(data) ? data : [];

      list.sort((a, b) =>
        String(b.effectiveFrom || "").localeCompare(
          String(a.effectiveFrom || "")
        )
      );

      setPrices(list);
    } catch (e) {
      setError(e.message || "가격 이력 조회 실패");
    } finally {
      setLoading(false);
    }
  }

  function openCreate() {
    setForm({
      productId: masterProductId,
      policyId: "",
      price: "",
      effectiveFrom: getLocalDateString(),
      effectiveTo: "",
    });

    setError("");
    setNotice("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    setForm({
      priceHistId: row.priceHistId,
      effectiveFrom: row.effectiveFrom,
      effectiveTo: row.effectiveTo || "",
    });

    setError("");
    setNotice("");
    setModal({ mode: "edit", row });
  }

  function closeModal() {
    if (submitting) return;
    setModal(null);
    setError("");
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");
    setNotice("");

    try {
      if (modal.mode === "create") {
        if (!form.policyId) {
          setError("가격 정책을 선택해주세요.");
          return;
        }

        if (!form.price || Number(form.price) <= 0) {
          setError("가격은 0보다 커야 합니다.");
          return;
        }

        if (!form.effectiveFrom) {
          setError("적용 시작일을 입력해주세요.");
          return;
        }

        if (
          form.effectiveTo &&
          form.effectiveTo < form.effectiveFrom
        ) {
          setError("종료일은 시작일보다 빠를 수 없습니다.");
          return;
        }

        const newStart = form.effectiveFrom;

        const previousOverlaps = prices.filter((row) => {
          return (
            row.effectiveFrom < newStart &&
            (!row.effectiveTo || row.effectiveTo >= newStart)
          );
        });

        const nextStart = prices
          .filter((row) => row.effectiveFrom > newStart)
          .map((row) => row.effectiveFrom)
          .sort()[0];

        const payload = {
          productId: masterProductId,
          policyId: form.policyId,
          price: Number(form.price),
          effectiveFrom: newStart,
          effectiveTo: form.effectiveTo || null,
        };

        const res = await apiFetch(PRICE_API, {
          method: "POST",
          body: JSON.stringify(payload),
        });

        const data = await readJson(res);

        if (!res.ok) {
          throw new Error(
            getErrorMessage(data, "가격 등록에 실패했습니다.")
          );
        }

        const messages = [];

        if (previousOverlaps.length > 0) {
          messages.push(
            `기존 가격 ${previousOverlaps.length}건의 종료일을 ${getPreviousDate(newStart)}로 자동 조정했습니다.`
          );
        }

        if (nextStart) {
          const expectedEnd = getPreviousDate(nextStart);

          if (
            !form.effectiveTo ||
            form.effectiveTo > expectedEnd
          ) {
            messages.push(
              `미래 예약 가격과 겹치지 않도록 신규 가격의 종료일을 ${expectedEnd}로 조정했습니다.`
            );
          }
        }

        setModal(null);
        await loadPrices();

        setNotice(
          messages.length > 0
            ? `가격이 등록되었습니다. ${messages.join(" ")}`
            : "가격이 정상적으로 등록되었습니다."
        );
      } else {
        const row = modal.row;

        if (
          form.effectiveTo &&
          form.effectiveTo < row.effectiveFrom
        ) {
          setError("종료일은 시작일보다 빠를 수 없습니다.");
          return;
        }

        const res = await apiFetch(
          `${PRICE_API}/${row.priceHistId}`,
          {
            method: "PUT",
            body: JSON.stringify({
              effectiveTo: form.effectiveTo || null,
            }),
          }
        );

        const data = await readJson(res);

        if (!res.ok) {
          throw new Error(
            getErrorMessage(data, "가격 종료일 수정에 실패했습니다.")
          );
        }

        setModal(null);
        await loadPrices();
        setNotice("가격 종료일이 수정되었습니다.");
      }
    } catch (e) {
      setError(e.message || "가격 처리 중 오류가 발생했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    if (
      !window.confirm(
        `'${row.policyName || row.policyId}' 가격 이력(${row.effectiveFrom} 시작)을 삭제하시겠습니까?`
      )
    ) {
      return;
    }

    setError("");
    setNotice("");

    try {
      const res = await apiFetch(
        `${PRICE_API}/${row.priceHistId}`,
        { method: "DELETE" }
      );

      if (!res.ok && res.status !== 204) {
        const data = await readJson(res);
        throw new Error(
          getErrorMessage(data, "가격 삭제에 실패했습니다.")
        );
      }

      await loadPrices();
      setNotice("가격 이력이 삭제되었습니다.");
    } catch (e) {
      setError(e.message || "가격 삭제 실패");
    }
  }

  function formatPrice(value) {
    if (value == null || value === "") return "—";
    return `${Number(value).toLocaleString("ko-KR")}원`;
  }

  function getPriceStatus(row) {
    const today = getLocalDateString();

    if (row.effectiveFrom > today) {
      return "적용 예정";
    }

    if (row.effectiveTo && row.effectiveTo < today) {
      return "종료";
    }

    return "적용 중";
  }

  function getStatusStyle(status) {
    if (status === "적용 중") {
      return {
        color: "#2a9d4e",
        fontWeight: 600,
      };
    }

    if (status === "적용 예정") {
      return {
        color: "#bc8422",
        fontWeight: 600,
      };
    }

    return {
      color: "#aaa",
    };
  }

  return (
    <div>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: 16,
          gap: 12,
        }}
      >
        <p
          style={{
            fontSize: 12,
            color: "var(--stone)",
            margin: 0,
            lineHeight: 1.6,
          }}
        >
          새 가격의 시작일이 기존 가격 기간과 겹치면 기존 가격의
          종료일을 전날로 자동 조정합니다. 동일 시작일 등록은
          허용하지 않습니다.
        </p>

        <button
          className="btn btn--primary btn--small"
          onClick={openCreate}
        >
          + 가격 등록
        </button>
      </div>

      {error && !modal && (
        <p
          role="alert"
          style={{
            color: "var(--rust)",
            fontSize: 13,
            marginBottom: 12,
          }}
        >
          {error}
        </p>
      )}

      {notice && (
        <p
          role="status"
          style={{
            color: "#2a9d4e",
            fontSize: 13,
            marginBottom: 12,
            lineHeight: 1.6,
          }}
        >
          {notice}
        </p>
      )}

      {loading ? (
        <p className="data-table-page__loading">
          불러오는 중…
        </p>
      ) : prices.length === 0 ? (
        <p style={{ color: "#aaa", fontSize: 13 }}>
          등록된 가격 이력이 없습니다.
        </p>
      ) : (
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                <th>가격 이력 ID</th>
                <th>단가 정책</th>
                <th>가격</th>
                <th>적용 시작일</th>
                <th>적용 종료일</th>
                <th>상태</th>
                <th style={{ width: 150 }}>작업</th>
              </tr>
            </thead>

            <tbody>
              {prices.map((row) => {
                const status = getPriceStatus(row);

                return (
                  <tr key={row.priceHistId}>
                    <td style={{ fontSize: 11, color: "#aaa" }}>
                      {row.priceHistId}
                    </td>

                    <td>{row.policyName || row.policyId || "—"}</td>

                    <td style={{ fontWeight: 600 }}>
                      {formatPrice(row.price)}
                    </td>

                    <td>{row.effectiveFrom || "—"}</td>

                    <td>{row.effectiveTo || "—"}</td>

                    <td>
                      <span
                        style={{
                          fontSize: 11,
                          ...getStatusStyle(status),
                        }}
                      >
                        {status}
                      </span>
                    </td>

                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button
                          className="btn btn--outline btn--small"
                          style={{ fontSize: 11 }}
                          onClick={() => openEdit(row)}
                        >
                          종료일 수정
                        </button>

                        <button
                          className="btn btn--small"
                          style={{
                            background: "var(--rust)",
                            color: "#fff",
                            border: "none",
                            fontSize: 11,
                          }}
                          onClick={() => handleDelete(row)}
                        >
                          삭제
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {modal && (
        <div
          className="modal-overlay"
          onClick={closeModal}
        >
          <div
            className="modal admin-modal"
            onClick={(e) => e.stopPropagation()}
            style={{
              maxWidth: 480,
              maxHeight: "80vh",
              overflowY: "auto",
            }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create"
                  ? "가격 이력 등록"
                  : "적용 종료일 수정"}
              </h2>

              <button
                className="modal__close"
                onClick={closeModal}
                type="button"
              >
                ✕
              </button>
            </div>

            <form
              onSubmit={handleSubmit}
              className="modal__body admin-form"
            >
              {modal.mode === "create" ? (
                <>
                  <label className="admin-form__field">
                    <span>단가 정책 *</span>

                    <SearchableSelect
                      value={form.policyId}
                      source={referenceSource("policyId")}
                      onChange={(next) => setForm((p) => ({ ...p, policyId: next }))}
                      placeholder="정책 검색"
                      required
                    />
                  </label>

                  <label className="admin-form__field">
                    <span>가격 (원) *</span>

                    <input
                      type="number"
                      min="1"
                      step="1"
                      value={form.price}
                      onChange={(e) =>
                        setForm((p) => ({
                          ...p,
                          price: e.target.value,
                        }))
                      }
                      required
                      placeholder="예: 89000"
                    />
                  </label>

                  <label className="admin-form__field">
                    <span>적용 시작일 *</span>

                    <input
                      type="date"
                      value={form.effectiveFrom}
                      onChange={(e) =>
                        setForm((p) => ({
                          ...p,
                          effectiveFrom: e.target.value,
                        }))
                      }
                      required
                    />
                  </label>

                  <label className="admin-form__field">
                    <span>
                      적용 종료일{" "}
                      <span
                        style={{
                          fontWeight: "normal",
                          color: "#888",
                        }}
                      >
                        (미입력 시 종료일 없음)
                      </span>
                    </span>

                    <input
                      type="date"
                      min={form.effectiveFrom || undefined}
                      value={form.effectiveTo}
                      onChange={(e) =>
                        setForm((p) => ({
                          ...p,
                          effectiveTo: e.target.value,
                        }))
                      }
                    />
                  </label>

                  <div
                    style={{
                      background: "var(--bg)",
                      borderRadius: "var(--radius)",
                      padding: 12,
                      color: "var(--stone)",
                      fontSize: 12,
                      lineHeight: 1.6,
                    }}
                  >
                    새 가격의 시작일과 기존 가격이 겹치면 기존 가격의
                    종료일이 하루 전으로 자동 변경됩니다.
                    동일 시작일의 가격이 이미 있으면 등록할 수 없습니다.
                  </div>
                </>
              ) : (
                <>
                  <label className="admin-form__field">
                    <span>가격 이력 ID (읽기 전용)</span>
                    <input value={form.priceHistId ?? ""} readOnly disabled />
                  </label>
                  <div
                    style={{
                      background: "var(--bg)",
                      borderRadius: "var(--radius)",
                      padding: "10px 14px",
                      marginBottom: 12,
                      fontSize: 13,
                    }}
                  >
                    <span style={{ color: "var(--stone)" }}>
                      현재 가격:{" "}
                    </span>

                    <strong>
                      {formatPrice(modal.row.price)}
                    </strong>

                    <span
                      style={{
                        color: "var(--stone)",
                        marginLeft: 12,
                      }}
                    >
                      시작일:{" "}
                    </span>

                    <strong>{modal.row.effectiveFrom}</strong>
                  </div>

                  <label className="admin-form__field">
                    <span>적용 종료일</span>

                    <input
                      type="date"
                      min={form.effectiveFrom || undefined}
                      value={form.effectiveTo}
                      onChange={(e) =>
                        setForm((p) => ({
                          ...p,
                          effectiveTo: e.target.value,
                        }))
                      }
                    />

                    <small>
                      다음 가격의 시작일과 중복되는 종료일은 저장할 수
                      없습니다.
                    </small>
                  </label>
                </>
              )}

              {error && (
                <p
                  role="alert"
                  style={{ color: "var(--rust)", fontSize: 13 }}
                >
                  {error}
                </p>
              )}

              <div className="modal__actions">
                <button
                  type="button"
                  className="btn btn--outline"
                  onClick={closeModal}
                  disabled={submitting}
                >
                  취소
                </button>

                <button
                  type="submit"
                  className="btn btn--primary"
                  disabled={submitting}
                >
                  {submitting
                    ? "처리 중…"
                    : modal.mode === "create"
                      ? "등록"
                      : "저장"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
