import { deleteConfirmMessage, deleteWithUsageConfirm, masterRowLabel } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { kstNow } from "../utils/kstDate";
import { useState } from "react";
import { useParams } from "react-router-dom";
import MasterTabs from "../components/MasterTabs";
import TableApiInfo from "../components/TableApiInfo";
import { apiFetch } from "../api/client";
import { isServerNameKey, serverNameOf } from "../config/serverNames";
import { referenceSource, toReferenceValue } from "../config/masterIdReferences";
import MasterFormField from "../components/MasterFormField";
import PlainSelect from "../components/PlainSelect";
import SearchableSelect from "../components/SearchableSelect";
import { SIZE_TYPE_OPTIONS, SEASON_HALF_OPTIONS, BRAND_KIND_OPTIONS } from "../config/fieldOptions";

const RESOURCES = [
  {
    key: "dim-brand", label: "브랜드", idField: "brandId", nameField: "brandName",
    columns: [
      { key: "brandId", label: "브랜드 ID" },
      { key: "brandName", label: "브랜드명" },
      { key: "parentBrandId", label: "상위 브랜드", reference: true },
      { key: "brandEngName", label: "영문명" },
      { key: "brandGroup", label: "그룹" },
      { key: "sellFeeRate", label: "수수료율" },
    ],
    fields: [
      { key: "brandId", label: "브랜드 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "brandName", label: "브랜드명", required: true },
      { key: "brandKind", label: "구분", type: "select", options: BRAND_KIND_OPTIONS, defaultValue: "상위 브랜드", required: true, uiOnly: true, initFrom: (row) => (row.parentBrandId != null ? "하위 브랜드" : "상위 브랜드") },
      { key: "parentBrandId", label: "상위 브랜드", reference: true, required: true, showWhen: { field: "brandKind", equals: "하위 브랜드" } },
      { key: "brandEngName", label: "영문명" },
      { key: "brandGroup", label: "그룹" },
      { key: "sellFeeRate", label: "수수료율", type: "number" },
    ],
  },
  {
    key: "dim-category", label: "카테고리", idField: "categoryId", nameField: "categoryName",
    columns: [
      { key: "categoryId", label: "카테고리 ID" },
      { key: "categoryName", label: "명칭" },
      { key: "categoryLevel", label: "레벨" },
      { key: "parentCategoryId", label: "상위 ID" }
    ],
    fields: [
      { key: "categoryId", label: "카테고리 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "categoryName", label: "카테고리명", required: true },
      { key: "categoryLevel", label: "레벨 (대/중/소)", required: true },
      { key: "parentCategoryId", label: "상위 카테고리 ID" },
    ],
  },
  {
    key: "dim-season", label: "시즌", idField: "seasonId", nameField: "seasonName",
    columns: [
      { key: "seasonId", label: "시즌 ID" },
      { key: "seasonName", label: "명칭" },
      { key: "year", label: "연도" },
      { key: "half", label: "시즌 구분" }
    ],
    fields: [
      { key: "seasonId", label: "시즌 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "seasonName", label: "시즌명", required: true },
      { key: "year", label: "연도", type: "select", options: "seasonYears", required: true },
      { key: "half", label: "구분", type: "select", options: SEASON_HALF_OPTIONS, required: true },
    ],
  },
  {
    key: "dim-collection", label: "컬렉션", idField: "collectionId", nameField: "collectionName",
    columns: [
      { key: "collectionId", label: "컬렉션 ID" },
      { key: "collectionName", label: "명칭" },
      { key: "seasonId", label: "시즌", reference: true }
    ],
    fields: [
      { key: "collectionId", label: "컬렉션 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "collectionName", label: "컬렉션명", required: true },
      { key: "seasonId", label: "시즌", reference: true, required: true },
    ],
  },
  {
    key: "dim-product-style", label: "상품 스타일", idField: "styleCode", nameField: "styleName",
    columns: [
      { key: "styleCode", label: "코드" },
      { key: "styleName", label: "명칭" },
      { key: "categoryId", label: "카테고리", reference: true },
      { key: "collectionId", label: "컬렉션", reference: true },
      { key: "brandId", label: "브랜드", reference: true }
    ],
    fields: [
      { key: "styleCode", label: "스타일 코드", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "styleName", label: "스타일명", required: true },
      { key: "categoryId", label: "카테고리", reference: true, required: true },
      { key: "collectionId", label: "컬렉션", reference: true },
      { key: "brandId", label: "브랜드", required: true, reference: true },
    ],
  },
  {
    key: "dim-product-color", label: "상품 컬러", idField: "colorId", nameField: "colorName",
    columns: [
      { key: "colorId", label: "컬러 ID" },
      { key: "colorName", label: "명칭" },
      { key: "colorCode", label: "코드" }
    ],
    fields: [
      {
        key: "colorId",
        label: "컬러 ID",
        hideOnCreate: true,
        readonlyOnEdit: true,
        generatedId: true
      },
      {
        key: "colorName",
        label: "컬러명",
        required: true
      },
      {
        key: "colorCode",
        label: "컬러코드 (HEX)",
        required: true,
        placeholder: "#000000"
      },
    ],
  },
  {
    key: "dim-product-size", label: "상품 사이즈", idField: "sizeId", nameField: "sizeName",
    columns: [
      { key: "sizeId", label: "사이즈 ID" },
      { key: "sizeName", label: "명칭" },
      { key: "sizeType", label: "유형" }
    ],
    fields: [
      {
        key: "sizeId",
        label: "사이즈 ID",
        hideOnCreate: true,
        readonlyOnEdit: true,
        generatedId: true
      },
      { key: "sizeName", label: "사이즈명", required: true },
      {
        key: "sizeType",
        label: "유형",
        type: "select",
        required: true,
        options: SIZE_TYPE_OPTIONS
      },
    ],
  },
  {
    key: "dim-price-policy", label: "단가 정책", idField: "policyId", nameField: "policyName",
    columns: [
      { key: "policyId", label: "정책 ID" },
      { key: "policyName", label: "명칭" }
    ],
    fields: [
      { key: "policyId", label: "정책 ID", hideOnCreate: true, readonlyOnEdit: true, generatedId: true },
      { key: "policyName", label: "정책명", required: true },
    ],
  },
];

export default function ProductMaster() {
  const { tab: tabParam } = useParams();
  const resource = RESOURCES.find((r) => r.key === tabParam) ?? RESOURCES[0];

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">상품·MD</p>
          <h2>마스터 데이터 관리</h2>
          <TableApiInfo resource={resource.key} />
        </div>
      </div>

      <MasterTabs base="/products/master" tabs={RESOURCES} active={resource.key} style={{ flexWrap: "wrap" }} />
      {resource.key === "dim-category"
        ? <CategoryMasterTable key={resource.key} resource={resource} />
        : <MasterTable key={resource.key} resource={resource} />}
    </div>
  );
}

function MasterTable({ resource }) {
  const list = usePagedList(resource.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() {
    const init = {};
    resource.fields.forEach((f) => {
      init[f.key] = f.key === "sizeType" ? "의류" : (f.defaultValue ?? "");
    });
    setForm(init);
    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    const next = { ...row };
    resource.fields.filter((f) => f.uiOnly && f.initFrom).forEach((f) => {
      next[f.key] = f.initFrom(row);
    });
    setForm(next);
    setError("");
    setModal({ mode: "edit" });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    const isShown = (f) => !f.showWhen || form[f.showWhen.field] === f.showWhen.equals;
    const missing = resource.fields.find((f) => f.showWhen && f.required && isShown(f) && !form[f.key]);
    if (missing) {
      setError(`${missing.label}을(를) 선택해 주세요.`);
      return;
    }

    setSubmitting(true);

    try {
      const now = kstNow();
      const payload = {
        ...form,
        createdAt: form.createdAt || now,
        updatedAt: now
      };

      // DB에서 자동 생성되는 내부 PK는 등록·수정 요청 본문에 포함하지 않습니다.
      resource.fields.filter((field) => field.generatedId).forEach((field) => {
        delete payload[field.key];
      });

      if (resource.key === "dim-product-size" && modal.mode === "create") {
        delete payload.sizeId;
      }

      resource.fields.filter((field) => field.reference).forEach((field) => {
        payload[field.key] = toReferenceValue(field.key, payload[field.key]);
      });

      // 화면에서만 쓰는 값은 보내지 않고, 숨겨진 조건부 필드는 비운다.
      resource.fields.filter((field) => field.uiOnly).forEach((field) => {
        delete payload[field.key];
      });
      resource.fields.filter((field) => field.showWhen && !isShown(field)).forEach((field) => {
        payload[field.key] = null;
      });

      let res;

      if (modal.mode === "create") {
        res = await apiFetch(`/${resource.key}`, {
          method: "POST",
          body: JSON.stringify(payload)
        });
      } else {
        res = await apiFetch(`/${resource.key}/${form[resource.idField]}`, {
          method: "PUT",
          body: JSON.stringify(payload)
        });
      }

      const data = await res.json().catch(() => ({}));

      if (!res.ok) {
        setError(data.message || "오류가 발생했습니다.");
        return;
      }

      setModal(null);
      await loadPage(page);
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    const id = row[resource.idField];

    if (!window.confirm(deleteConfirmMessage(row, id, resource.label, masterRowLabel(resource, row)))) return;

    const res = await deleteWithUsageConfirm(`/${resource.key}/${id}`);
    if (res === null) return;

    if (res.ok || res.status === 204) {
      await loadPage(page);
    } else {
      const d = await res.json().catch(() => ({}));
      alert(d.message || "삭제 실패");
    }
  }

  function isValidHexColor(value) {
    return /^#([0-9A-F]{3}|[0-9A-F]{6})$/i.test(value || "");
  }

  return (
    <>
      <HeadActions><button
          className="btn btn--primary btn--small"
          onClick={openCreate}
        >
          + 등록
        </button></HeadActions>

            <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (ID·이름·코드 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}</p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  {resource.columns.map((c) => (
                    <SortTh key={c.key} columnKey={c.key} sortable={c.key === resource.nameField || !isServerNameKey(c.key)} {...list.sortProps}>{c.label}</SortTh>
                  ))}
                  <th style={{ width: 100 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row, i) => (
                  <tr key={i}>
                    {resource.columns.map((c) => (
                      <td key={c.key}>
                        {resource.key === "dim-product-color" && c.key === "colorCode" && row.colorCode ? (
                          <span style={{ display: "inline-flex", alignItems: "center", gap: 8 }}>
                            <span
                              style={{
                                display: "inline-block",
                                width: 18,
                                height: 18,
                                border: "1px solid #ccc",
                                borderRadius: 4,
                                backgroundColor: isValidHexColor(row.colorCode)
                                  ? row.colorCode
                                  : "transparent"
                              }}
                            />
                            {row.colorCode}
                          </span>
                        ) : c.reference ? (
                          (serverNameOf(row, c.key) ?? row[c.key] ?? "—")
                        ) : (
                          row[c.key] ?? "—"
                        )}
                      </td>
                    ))}
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        {/* 상품 사이즈는 코드에 이름이 들어 있어 수정할 값이 없다(삭제 후 재등록) */}
                        {resource.key !== "dim-product-size" && (
                          <button
                            className="btn btn--outline btn--small"
                            style={{ fontSize: 11 }}
                            onClick={() => openEdit(row)}
                          >
                            수정
                          </button>
                        )}
                        <button
                          className="btn btn--small"
                          style={{
                            fontSize: 11,
                            background: "var(--rust)",
                            color: "#fff",
                            border: "none"
                          }}
                          onClick={() => handleDelete(row)}
                        >
                          삭제
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <ListPager {...list.pagerProps} />
        </>
      )}

      {modal && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={(e) => e.stopPropagation()}
            style={{
              maxWidth: 520,
              maxHeight: "80vh",
              overflowY: "auto"
            }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create"
                  ? `${resource.label} 등록`
                  : `${resource.label} 수정`}
              </h2>
              <button
                className="modal__close"
                onClick={() => setModal(null)}
              >
                ✕
              </button>
            </div>

            <form
              onSubmit={handleSubmit}
              className="modal__body admin-form"
            >
              {resource.fields
                .filter((f) => !(modal.mode === "create" && f.hideOnCreate))
                .map((f) => (
                  <MasterFormField
                    key={f.key}
                    field={f}
                    form={form}
                    setForm={setForm}
                    mode={modal.mode}
                    disabled={modal.mode === "edit" && (f.readonlyOnEdit
                      || (resource.key === "dim-season" && /^[0-9]{2}(SS|FW)$/.test(form.seasonId || "") && ["year", "half"].includes(f.key)))}
                  >
                    {resource.key === "dim-product-color" && f.key === "colorCode" && (
                      <span
                        style={{
                          display: "flex",
                          alignItems: "center",
                          gap: 8,
                          marginTop: 6,
                          fontSize: 12,
                          color: "var(--stone)"
                        }}
                      >
                        <span
                          style={{
                            display: "inline-block",
                            width: 24,
                            height: 24,
                            border: "1px solid #ccc",
                            borderRadius: 4,
                            backgroundColor: isValidHexColor(form.colorCode)
                              ? form.colorCode
                              : "transparent"
                          }}
                        />
                        {isValidHexColor(form.colorCode)
                          ? form.colorCode
                          : "HEX 예시: #000000"}
                      </span>
                    )}
                  </MasterFormField>
                ))}


              {error && (
                <p style={{ color: "var(--rust)", fontSize: 13 }}>
                  {error}
                </p>
              )}

              <div className="modal__actions">
                <button
                  type="button"
                  className="btn btn--outline"
                  onClick={() => setModal(null)}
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
    </>
  );
}

function CategoryMasterTable({ resource }) {
  const list = usePagedList(resource.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() {
    setForm({
      categoryName: "",
      categoryLevel: "대",
      parentCategoryId: ""
    });
    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    setForm({ ...row });
    setError("");
    setModal({ mode: "edit" });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      if (!form.categoryName?.trim()) {
        setError("카테고리명을 입력해 주세요.");
        return;
      }

      if (form.categoryLevel === "중" && !form.parentCategoryId) {
        setError("상위 대분류를 선택해 주세요.");
        return;
      }

      const now = kstNow();
      const payload = {
        ...form,
        categoryName: form.categoryName.trim(),
        parentCategoryId: form.categoryLevel === "대"
          ? null
          : (form.parentCategoryId || null),
        createdAt: form.createdAt || now,
        updatedAt: now,
      };

      if (modal.mode === "create") {
        delete payload.categoryId;
      }

      const res = modal.mode === "create"
        ? await apiFetch(`/${resource.key}`, {
            method: "POST",
            body: JSON.stringify(payload),
          })
        : await apiFetch(`/${resource.key}/${form.categoryId}`, {
            method: "PUT",
            body: JSON.stringify(payload),
          });

      const data = await res.json().catch(() => ({}));

      if (!res.ok) {
        setError(data.message || "카테고리 저장 중 오류가 발생했습니다.");
        return;
      }

      setModal(null);
      await loadPage(page);
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    const id = row.categoryId;

    if (!window.confirm(`'${row.categoryName}' 카테고리를 삭제하시겠습니까?`)) return;

    const res = await deleteWithUsageConfirm(`/${resource.key}/${id}`);
    if (res === null) return;

    if (res.ok || res.status === 204) {
      await loadPage(page);
    } else {
      const data = await res.json().catch(() => ({}));
      alert(data.message || "삭제 실패");
    }
  }

  function levelLabel(level) {
    if (level === "대") return "대분류";
    if (level === "중") return "중분류";
    if (level === "소") return "소분류 (기존 데이터)";
    return level || "—";
  }

  const isLegacySmall = modal?.mode === "edit" && form.categoryLevel === "소";

  return (
    <>
      <HeadActions><button
          className="btn btn--primary btn--small"
          onClick={openCreate}
        >
          + 등록
        </button></HeadActions>

            <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (ID·이름·코드 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "등록된 카테고리가 없습니다."}</p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <SortTh columnKey="categoryId" {...list.sortProps}>카테고리 ID</SortTh>
                  <SortTh columnKey="categoryName" {...list.sortProps}>카테고리명</SortTh>
                  <SortTh columnKey="categoryLevel" {...list.sortProps}>레벨</SortTh>
                  <SortTh columnKey="parentCategoryId" {...list.sortProps}>상위 카테고리</SortTh>
                  <th style={{ width: 100 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.categoryId}>
                    <td>{row.categoryId}</td>
                    <td>{row.categoryName}</td>
                    <td>{levelLabel(row.categoryLevel)}</td>
                    <td>{row.parentCategoryId ? (row.parentCategoryName || row.parentCategoryId) : "—"}</td>
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button
                          className="btn btn--outline btn--small"
                          style={{ fontSize: 11 }}
                          onClick={() => openEdit(row)}
                        >
                          수정
                        </button>
                        <button
                          className="btn btn--small"
                          style={{
                            fontSize: 11,
                            background: "var(--rust)",
                            color: "#fff",
                            border: "none"
                          }}
                          onClick={() => handleDelete(row)}
                        >
                          삭제
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <ListPager {...list.pagerProps} />
        </>
      )}

      {modal && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={(e) => e.stopPropagation()}
            style={{
              maxWidth: 520,
              maxHeight: "80vh",
              overflowY: "auto"
            }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create" ? "카테고리 등록" : "카테고리 수정"}
              </h2>
              <button
                className="modal__close"
                onClick={() => setModal(null)}
              >
                ✕
              </button>
            </div>

            <form onSubmit={handleSubmit} className="modal__body admin-form">
              <label className="admin-form__field">
                <span>카테고리 단계 *</span>
                <PlainSelect
                  value={form.categoryLevel ?? "대"}
                  options={[
                    { value: "대", label: "대분류" },
                    { value: "중", label: "중분류" },
                    ...(isLegacySmall ? [{ value: "소", label: "소분류 (기존 데이터)" }] : []),
                  ]}
                  onChange={(next) => setForm((p) => ({
                    ...p,
                    categoryLevel: next,
                    parentCategoryId: next === "대" ? "" : p.parentCategoryId,
                  }))}
                  required
                  disabled={isLegacySmall}
                />
              </label>

              {form.categoryLevel === "중" && (
                <label className="admin-form__field">
                  <span>상위 대분류 *</span>
                  <SearchableSelect
                    value={form.parentCategoryId ?? ""}
                    source={referenceSource("parentCategoryId")}
                    onChange={(next) => setForm((p) => ({
                      ...p,
                      parentCategoryId: next
                    }))}
                    placeholder="대분류를 선택하세요"
                    required
                  />
                </label>
              )}

              {isLegacySmall && (
                <p style={{ fontSize: 12, color: "var(--stone)" }}>
                  기존 소분류 데이터입니다. 기존 상위 카테고리 연결을 유지합니다.
                </p>
              )}

              <label className="admin-form__field">
                <span>카테고리명 *</span>
                <input
                  type="text"
                  value={form.categoryName ?? ""}
                  onChange={(e) => setForm((p) => ({
                    ...p,
                    categoryName: e.target.value
                  }))}
                  required
                />
              </label>

              {modal.mode !== "create" && (
                <label className="admin-form__field">
                  <span>카테고리 ID</span>
                  <input
                    type="text"
                    value={form.categoryId ?? ""}
                    disabled
                  />
                </label>
              )}

              {error && (
                <p style={{ color: "var(--rust)", fontSize: 13 }}>
                  {error}
                </p>
              )}

              <div className="modal__actions">
                <button
                  type="button"
                  className="btn btn--outline"
                  onClick={() => setModal(null)}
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
    </>
  );
}
