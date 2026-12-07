import { kstNow } from "../utils/kstDate";
import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiFetch, resolveImageUrl } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import { serverNameOf } from "../config/serverNames";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { deleteWithUsageConfirm } from "../utils/rowLabel";

const MASTER_API = "/product-masters";
const SKU_API = "/product-skus";
const OPTION_API = "/product-options";
const PRODUCT_API = "/admin/products";
const STOCK_API = "/admin/inventory/stock";
const COLOR_API = "/dim-product-color";
const SIZE_API = "/dim-product-size";

const EMPTY_FORM = {
  styleCode: "",
  productName: "",
  season: "",
  brandLine: "",
  brandName: "",
  categoryName: "",
  colors: "",
  sizes: "",
};

function getImageUrl(row) {
  return row?.imageUrl ? resolveImageUrl(row.imageUrl) : null;
}

async function readJson(res) {
  return res.json().catch(() => ({}));
}

function parseOptions(value) {
  return [
    ...new Set(
      String(value || "")
        .split(/[,，\n]/)
        .map((item) => item.trim())
        .filter(Boolean)
    ),
  ];
}

export default function ProductCatalog() {
  const navigate = useNavigate();
  const [rows, setRows] = useState([]);
  const [stock, setStock] = useState({});
  const [colorOptions, setColorOptions] = useState([]);
  const [sizeOptions, setSizeOptions] = useState([]);
  // 서버에서 상품 마스터를 한 페이지(기본 20건)만 가져오고, 그 페이지의 옵션·SKU·재고만 덧붙인다.
  const list = usePagedList("product-masters", { path: `${MASTER_API}/page` });
  const [enriching, setEnriching] = useState(false);
  const loading = list.loading || enriching;
  const [submitting, setSubmitting] = useState(false);
  const [uploading, setUploading] = useState(false);

  const [modal, setModal] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState("");
  const [expanded, setExpanded] = useState({});

  const fileRef = useRef(null);

  useEffect(() => {
    loadMasterData();
  }, []);

  // 컬러·사이즈는 드롭다운이 아니라 체크박스 목록이라 한 번에 불러온다. 스타일·카테고리·시즌·브랜드는 서버 검색 드롭다운이 직접 조회한다.
  async function loadMasterData() {
    const [colorRes, sizeRes] = await Promise.all([
      apiFetch(`${COLOR_API}?size=200`),
      apiFetch(`${SIZE_API}?size=200`),
    ]);
    if (colorRes.ok) {
      const d = await readJson(colorRes);
      setColorOptions(Array.isArray(d) ? d : d.content ?? []);
    }
    if (sizeRes.ok) {
      const d = await readJson(sizeRes);
      setSizeOptions(Array.isArray(d) ? d : d.content ?? []);
    }
  }

  // 현재 페이지의 상품 마스터에 옵션·SKU 상태·이미지·재고를 덧붙인다(화면에 보이는 것만 조회).
  useEffect(() => {
    let cancelled = false;
    async function enrich() {
      const masterList = list.rows;
      if (masterList.length === 0) { setRows([]); return; }
      setEnriching(true);
      try {
        const optionLists = await Promise.all(
          masterList.map(async (master) => {
            try {
              const optionRes = await apiFetch(`${OPTION_API}/${master.masterProductId}`);
              if (!optionRes.ok) return [];
              const optionData = await readJson(optionRes);
              return Array.isArray(optionData) ? optionData : [];
            } catch {
              return [];
            }
          })
        );

        const skuIds = [...new Set(optionLists.flat().map((o) => o.skuProductId).filter(Boolean))];
        const skuMap = {};
        if (skuIds.length > 0) {
          // 주소가 서버 헤더 한도(약 8KB)를 넘지 않도록 50개씩 나눠 조회한다.
          const chunks = [];
          for (let i = 0; i < skuIds.length; i += 50) chunks.push(skuIds.slice(i, i + 50));
          const [skuResponses, stockRes] = await Promise.all([
            Promise.all(chunks.map((ids) => apiFetch(`${PRODUCT_API}/by-ids?ids=${ids.map(encodeURIComponent).join(",")}`))),
            apiFetch(STOCK_API),
          ]);
          for (const skuRes of skuResponses) {
            if (!skuRes.ok) continue;
            const skuData = await readJson(skuRes);
            (Array.isArray(skuData) ? skuData : []).forEach((product) => { skuMap[product.productId] = product; });
          }
          if (stockRes.ok) setStock(await readJson(stockRes));
        }

        if (cancelled) return;
        setRows(masterList.map((master, index) => ({
          ...master,
          options: optionLists[index].map((option) => {
            const sku = skuMap[option.skuProductId] || {};
            return {
              ...sku,
              ...option,
              statusCode: sku.statusCode,
              imageUrl: sku.imageUrl || master.imageUrl,
            };
          }),
        })));
      } catch (e) {
        if (!cancelled) alert(e.message || "상품 목록을 불러오지 못했습니다.");
      } finally {
        if (!cancelled) setEnriching(false);
      }
    }
    enrich();
    return () => { cancelled = true; };
  }, [list.rows]);

  const loadData = list.reload;

  function openCreate() {
    setForm({ ...EMPTY_FORM });
    setError("");
    if (fileRef.current) fileRef.current.value = "";
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    setForm({
      masterProductId: row.masterProductId,
      styleCode: row.styleCode || "",
      productName: row.productName || "",
      season: row.season || "",
      brandLine: row.brandLine || "",
      brandName: row.brandName || "",
      categoryName: row.categoryPath || row.categoryName || "",
      imageUrl: row.imageUrl || "",
    });

    setError("");
    if (fileRef.current) fileRef.current.value = "";
    setModal({ mode: "edit", row });
  }

  function updateForm(key, value) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  function openStockIn(master, option) {
    const params = new URLSearchParams({
      productId: option.skuProductId,
      masterProductId: master.masterProductId,
      productName: master.productName || "",
      styleCode: master.styleCode || "",
      color: option.color || "",
      size: option.size || "",
    });

    navigate(`/inventory/stock-in?${params.toString()}`);
  }

  // 이미지 업로드
  async function uploadImage(productId, file) {
    setUploading(true);

    try {
      const fd = new FormData();
      fd.append("file", file);

      const res = await apiFetch(`/upload/product-image/${productId}`, {
        method: "POST",
        body: fd,
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(data.message || "이미지 업로드 실패");
      }

      return data.imageUrl;
    } finally {
      setUploading(false);
    }
  }

  // 상품 기본정보 수정
  async function saveMaster(masterProductId, imageUrl) {
    const now = kstNow();

    const payload = {
      masterProductId,
      styleCode: form.styleCode.trim(),
      productName: form.productName.trim(),
      season: form.season.trim(),
      brandLine: form.brandLine.trim(),
      imageUrl: imageUrl ?? form.imageUrl ?? null,
      updatedAt: now,
    };

    const res = await apiFetch(`${MASTER_API}/${masterProductId}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });

    const data = await readJson(res);

    if (!res.ok) {
      throw new Error(data.message || "상품 정보 수정 실패");
    }

    return data;
  }

  // 상품 등록 및 수정
  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      const now = kstNow();
      const file = fileRef.current?.files?.[0];

      const masterPayload = {
        styleCode: form.styleCode.trim(),
        productName: form.productName.trim(),
        season: form.season.trim(),
        brandLine: form.brandLine.trim(),
        imageUrl: form.imageUrl || null,
        updatedAt: now,
      };

      if (modal.mode === "create") {
        const colors = parseOptions(form.colors);
        const sizes = parseOptions(form.sizes);

        if (!colors.length) {
          throw new Error("컬러를 하나 이상 입력해 주세요.");
        }

        if (!sizes.length) {
          throw new Error("사이즈를 하나 이상 입력해 주세요.");
        }

        // 1. 상품 기본정보 등록
        const masterRes = await apiFetch(MASTER_API, {
          method: "POST",
          body: JSON.stringify({
            ...masterPayload,
            createdAt: now,
          }),
        });

        const masterData = await readJson(masterRes);

        if (!masterRes.ok) {
          throw new Error(masterData.message || "상품 등록 실패");
        }

        const masterProductId = masterData.masterProductId;

        if (!masterProductId) {
          throw new Error("등록된 상품 ID를 확인할 수 없습니다.");
        }

        // 2. 컬러 × 사이즈 조합으로 SKU 자동 생성
        const skuRes = await apiFetch(`${SKU_API}/${masterProductId}`, {
          method: "POST",
          body: JSON.stringify({ colors, sizes }),
        });

        const skuData = await readJson(skuRes);

        if (!skuRes.ok) {
          throw new Error(
            skuData.message || "상품은 등록되었지만 SKU 생성에 실패했습니다."
          );
        }

        // 3. 대표 SKU에 이미지 업로드
        if (file) {
          const createdOptions = Array.isArray(skuData) ? skuData : [];
          const firstSku = createdOptions[0];

          if (firstSku?.skuProductId) {
            const image = await uploadImage(firstSku.skuProductId, file);

            if (image) {
              await saveMaster(masterProductId, image);
            }
          }
        }
      } else {
        // 기존 상품 기본정보 수정
        const masterProductId = form.masterProductId;

        await saveMaster(masterProductId);

        // 이미지 파일이 선택된 경우 첫 번째 SKU에 업로드
        if (file) {
          const firstOption = modal.row.options?.[0];

          if (!firstOption?.skuProductId) {
            throw new Error("이미지를 업로드할 SKU가 없습니다.");
          }

          const image = await uploadImage(
            firstOption.skuProductId,
            file
          );

          if (image) {
            await saveMaster(masterProductId, image);
          }
        }
      }

      setModal(null);
      await loadData();
    } catch (e) {
      setError(e.message || "오류가 발생했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  // 상품 삭제
  async function handleDelete(row) {
    if (
      !window.confirm(
        `"${row.productName}" 상품을 삭제하시겠습니까?\nSKU ${row.options.length}개도 함께 삭제됩니다.`
      )
    ) {
      return;
    }

    const res = await deleteWithUsageConfirm(`${MASTER_API}/${row.masterProductId}`);
    if (res === null) return;

    if (res.ok) {
      await loadData();
    } else {
      const d = await readJson(res);
      alert(d.message || "삭제 실패");
    }
  }

  // SKU 판매상태 변경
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
      await loadData();
    } else {
      const d = await readJson(res);
      alert(d.message || "상태 변경 실패");
    }
  }

  // 상품 이미지 삭제
  async function handleDeleteImage(row) {
    if (!window.confirm("상품 이미지를 삭제하시겠습니까?")) return;

    const firstOption = row.options?.[0];

    if (firstOption?.skuProductId) {
      const imageRes = await apiFetch(
        `/upload/product-image/${firstOption.skuProductId}`,
        { method: "DELETE" }
      );

      if (!imageRes.ok) {
        alert("이미지 파일 삭제 실패");
        return;
      }
    }

    const res = await apiFetch(`${MASTER_API}/${row.masterProductId}`, {
      method: "PUT",
      body: JSON.stringify({
        ...row,
        imageUrl: null,
        updatedAt: kstNow(),
      }),
    });

    if (!res.ok) {
      const d = await readJson(res);
      alert(d.message || "이미지 정보 삭제 실패");
      return;
    }

    setForm((prev) => ({ ...prev, imageUrl: "" }));
    await loadData();
  }

  function toggleExpanded(masterProductId) {
    setExpanded((prev) => ({
      ...prev,
      [masterProductId]: !prev[masterProductId],
    }));
  }

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">상품·MD</p>
          <h2>상품</h2>
          <TableApiInfo
            table={["dim_product_master", "dim_product", "dim_product_option"]}
            api={["/api/product-masters", "/api/product-skus", "/api/product-options", "/api/admin/products"]}
          />
        </div>

        <button
          className="btn btn--primary btn--small"
          onClick={openCreate}
        >
          + 등록
        </button>
      </div>

      <ListToolbar {...list.toolbarProps} placeholder="상품명·스타일·상품 ID 검색" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}

      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : rows.length === 0 && !loading ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}</p>
      ) : (
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                <th>이미지</th>
                <SortTh columnKey="masterProductId" {...list.sortProps}>상품 ID</SortTh>
                <SortTh columnKey="productName" {...list.sortProps}>상품명</SortTh>
                <SortTh columnKey="styleCode" {...list.sortProps}>스타일</SortTh>
                <SortTh columnKey="brandId" {...list.sortProps}>브랜드</SortTh>
                <SortTh columnKey="categoryId" {...list.sortProps}>카테고리</SortTh>
                <SortTh columnKey="season" {...list.sortProps}>시즌</SortTh>
                <th>컬러</th>
                <th>사이즈</th>
                <th>상품 옵션 수</th>
                <th>작업</th>
              </tr>
            </thead>

            <tbody>
              {rows.map((row) => {
                const colors = [
                  ...new Set(row.options.map((o) => o.color)),
                ];

                const sizes = [
                  ...new Set(row.options.map((o) => o.size)),
                ];

                return (
                  <>
                    <tr key={row.masterProductId}>
                      <td>
                        {getImageUrl(row) ? (
                          <img
                            src={getImageUrl(row)}
                            alt=""
                            style={{
                              width: 36,
                              height: 36,
                              objectFit: "cover",
                              borderRadius: 4,
                            }}
                          />
                        ) : (
                          <span style={{ fontSize: 10, color: "#bbb" }}>
                            없음
                          </span>
                        )}
                      </td>

                      <td style={{ fontSize: 11, color: "#aaa", maxWidth: 80, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }} title={row.masterProductId}>
                        {row.masterProductId?.slice(0, 8)}…
                      </td>
                      <td>{row.productName}</td>
                      <td>{serverNameOf(row, "styleCode") ? `${serverNameOf(row, "styleCode")} (${row.styleCode})` : row.styleCode}</td>
                      <td>{row.brandName || row.brandLine || "—"}</td>

                      {/* 대분류 > 중분류 형태로 표시 */}
                      <td>
                        {row.categoryPath || row.categoryName || row.categoryId || "—"}
                      </td>

                      <td>{row.season}</td>
                      <td style={{ maxWidth: 120, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }} title={colors.join(", ")}>{colors.join(", ") || "—"}</td>
                      <td style={{ maxWidth: 100, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }} title={sizes.join(", ")}>{sizes.join(", ") || "—"}</td>
                      <td>{row.options.length}</td>

                      <td>
                        <div style={{ display: "flex", gap: 4, flexWrap: "nowrap", alignItems: "center" }}>
                          <button
                            className="btn btn--outline btn--small"
                            onClick={() => navigate(`/products/catalog/${row.masterProductId}`)}
                          >
                            상세
                          </button>

                          <button
                            className="btn btn--outline btn--small"
                            onClick={() => toggleExpanded(row.masterProductId)}
                          >
                            {expanded[row.masterProductId] ? "옵션 닫기" : "옵션 보기"}
                          </button>

                          <button
                            className="btn btn--outline btn--small"
                            onClick={() => openEdit(row)}
                          >
                            수정
                          </button>

                          <button
                            className="btn btn--small"
                            style={{
                              background: "var(--rust)",
                              color: "#fff",
                              border: "none",
                            }}
                            onClick={() => handleDelete(row)}
                          >
                            삭제
                          </button>
                        </div>
                      </td>
                    </tr>

                    {expanded[row.masterProductId] && (
                      <tr key={`${row.masterProductId}-options`} className="product-options-row">
                        <td colSpan={11}>
                          <div style={{ padding: 10 }}>
                            <strong>컬러·사이즈별 상품 옵션 재고</strong>

                            {row.options.length === 0 ? (
                              <p>등록된 SKU가 없습니다.</p>
                            ) : (
                              <table style={{ marginTop: 10 }}>
                                <thead>
                                  <tr>
                                    <th>옵션 ID</th>
                                    <th>상품 옵션 코드</th>
                                    <th>컬러</th>
                                    <th>사이즈</th>
                                    <th>판매상태</th>
                                    <th>재고</th>
                                    <th>작업</th>
                                  </tr>
                                </thead>

                                <tbody>
                                  {row.options.map((option) => (
                                    <tr key={option.optionId}>
                                      <td>{option.optionId ?? "—"}</td>
                                      <td>{option.skuProductId}</td>
                                      <td>{option.color}</td>
                                      <td>{option.size}</td>
                                      <td>{option.statusCode || "—"}</td>
                                      <td>
                                        {stock[option.skuProductId] ?? 0}
                                      </td>
                                      <td>
                                        <div style={{ display: "flex", gap: 4, alignItems: "center" }}>
                                          <button
                                            className="btn btn--outline btn--small"
                                            onClick={() => openStockIn(row, option)}
                                          >
                                            재고 입고
                                          </button>
                                          <button
                                            className="btn btn--outline btn--small"
                                            onClick={() => handleStatus(option)}
                                          >
                                            {option.statusCode === "단종"
                                              ? "판매재개"
                                              : "판매중단"}
                                          </button>
                                        </div>
                                      </td>
                                    </tr>
                                  ))}
                                </tbody>
                              </table>
                            )}
                          </div>
                        </td>
                      </tr>
                    )}
                  </>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      <ListPager {...list.pagerProps} />

      {modal && (
        <div
          className="modal-overlay"
          onClick={() => !submitting && setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={(e) => e.stopPropagation()}
            style={{
              maxWidth: 560,
              maxHeight: "85vh",
              overflowY: "auto",
            }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create"
                  ? "상품 등록"
                  : "상품 기본정보 수정"}
              </h2>

              <button
                className="modal__close"
                onClick={() => !submitting && setModal(null)}
              >
                ✕
              </button>
            </div>

            <form onSubmit={handleSubmit} className="modal__body admin-form">
              <label className="admin-form__field">
                <span>상품명 *</span>
                <input
                  value={form.productName}
                  onChange={(e) => updateForm("productName", e.target.value)}
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>스타일 *</span>
                <SearchableSelect
                  value={form.styleCode}
                  source={referenceSource("styleCode")}
                  onChange={async (next) => {
                    updateForm("styleCode", next);
                    updateForm("brandName", "");
                    updateForm("categoryName", "");
                    updateForm("brandLine", "");
                    if (!next) return;
                    // 브랜드·카테고리는 스타일에 있다. 선택한 스타일 한 건과 그 브랜드 한 건만 조회해 채운다.
                    const styleRes = await apiFetch(`/dim-product-style/${encodeURIComponent(next)}`).catch(() => null);
                    const style = styleRes?.ok ? await readJson(styleRes) : null;
                    updateForm("brandName", style?.brandName || "");
                    updateForm("categoryName", style?.categoryPath || style?.categoryName || "");
                    if (!style?.brandId) return;
                    const brandRes = await apiFetch(`/dim-brand/${encodeURIComponent(style.brandId)}`).catch(() => null);
                    const brand = brandRes?.ok ? await readJson(brandRes) : null;
                    updateForm("brandLine", brand?.brandGroup || "");
                  }}
                  placeholder="스타일을 검색하세요"
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>브랜드</span>
                <input
                  type="text"
                  value={form.brandName || ""}
                  placeholder="스타일을 선택하면 스타일의 브랜드가 자동으로 정해집니다"
                  readOnly
                  style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
                />
              </label>

              <label className="admin-form__field">
                <span>카테고리</span>
                <input
                  type="text"
                  value={form.categoryName || ""}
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
                  onChange={(next) => updateForm("season", next)}
                  placeholder="시즌을 검색하세요"
                  required
                />
              </label>

              {modal.mode === "create" && (
                <>
                  <div className="admin-form__field">
                    <span>컬러 * <span style={{ fontWeight: "normal", color: "#888" }}>(복수 선택 가능)</span></span>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: 8, marginTop: 6 }}>
                      {colorOptions.map((c) => {
                        const selected = parseOptions(form.colors).includes(c.colorName);
                        return (
                          <label key={c.colorId} style={{ display: "flex", alignItems: "center", gap: 4, fontSize: 13, cursor: "pointer" }}>
                            <input
                              type="checkbox"
                              checked={selected}
                              onChange={() => {
                                const current = parseOptions(form.colors);
                                const next = selected
                                  ? current.filter((v) => v !== c.colorName)
                                  : [...current, c.colorName];
                                updateForm("colors", next.join(", "));
                              }}
                            />
                            {c.colorCode && (
                              <span style={{ width: 12, height: 12, borderRadius: "50%", background: c.colorCode, border: "1px solid #ccc", display: "inline-block" }} />
                            )}
                            {c.colorName}
                          </label>
                        );
                      })}
                    </div>
                    {!parseOptions(form.colors).length && (
                      <p style={{ fontSize: 12, color: "var(--rust)", marginTop: 4 }}>컬러를 하나 이상 선택해 주세요.</p>
                    )}
                  </div>

                  <div className="admin-form__field">
                    <span>사이즈 * <span style={{ fontWeight: "normal", color: "#888" }}>(복수 선택 가능)</span></span>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: 8, marginTop: 6 }}>
                      {sizeOptions.map((s) => {
                        const selected = parseOptions(form.sizes).includes(s.sizeName);
                        return (
                          <label key={s.sizeId} style={{ display: "flex", alignItems: "center", gap: 4, fontSize: 13, cursor: "pointer" }}>
                            <input
                              type="checkbox"
                              checked={selected}
                              onChange={() => {
                                const current = parseOptions(form.sizes);
                                const next = selected
                                  ? current.filter((v) => v !== s.sizeName)
                                  : [...current, s.sizeName];
                                updateForm("sizes", next.join(", "));
                              }}
                            />
                            {s.sizeName}
                            <span style={{ fontSize: 11, color: "#aaa" }}>({s.sizeType})</span>
                          </label>
                        );
                      })}
                    </div>
                    {!parseOptions(form.sizes).length && (
                      <p style={{ fontSize: 12, color: "var(--rust)", marginTop: 4 }}>사이즈를 하나 이상 선택해 주세요.</p>
                    )}
                  </div>

                  <p style={{ fontSize: 12, color: "#888" }}>
                    컬러와 사이즈의 모든 조합으로 SKU가 생성됩니다.
                    예: 컬러 3개 × 사이즈 4개 = SKU 12개
                  </p>
                </>
              )}

              {modal.mode === "edit" && (
                <p style={{ fontSize: 12, color: "#888" }}>
                  기존 SKU의 컬러와 사이즈 조합은 수정하지 않습니다.
                </p>
              )}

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

                    {modal.mode === "edit" && (
                      <button
                        type="button"
                        className="btn btn--small"
                        style={{
                          background: "var(--rust)",
                          color: "#fff",
                          border: "none",
                        }}
                        onClick={() => handleDeleteImage(modal.row)}
                      >
                        이미지 삭제
                      </button>
                    )}
                  </div>
                )}

                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp"
                  ref={fileRef}
                  style={{ fontSize: 12 }}
                />

                <p style={{ fontSize: 11, color: "#888" }}>
                  JPG, PNG, WEBP 이미지 지원
                </p>
              </div>

              {error && (
                <p style={{ color: "var(--rust)", fontSize: 13 }}>
                  {error}
                </p>
              )}

              <div className="modal__actions">
                <button
                  type="button"
                  className="btn btn--outline"
                  onClick={() => !submitting && setModal(null)}
                >
                  취소
                </button>

                <button
                  type="submit"
                  className="btn btn--primary"
                  disabled={submitting || uploading}
                >
                  {submitting || uploading
                    ? "처리 중…"
                    : modal.mode === "create"
                    ? "상품 및 SKU 등록"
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
