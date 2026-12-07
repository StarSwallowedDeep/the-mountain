import { useState } from "react";
import HeadActions from "../components/HeadActions";
import { useNavigate } from "react-router-dom";
import PlainSelect from "../components/PlainSelect";
import TableApiInfo from "../components/TableApiInfo";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { PROMOTION_ACTIVE_OPTIONS, PROMOTION_TYPE_OPTIONS } from "../config/fieldOptions";
import {
  createPromotion,
  deletePromotion,
  updatePromotion,
} from "../api/promotionApi";

const EMPTY_FORM = {
  promotionName: "",
  promotionType: "FIXED_PRICE",
  discountRate: "",
  startDate: "",
  endDate: "",
  description: "",
  isActive: "Y",
};

const STATUS_LABELS = {
  SCHEDULED: "진행 예정",
  ACTIVE: "진행 중",
  ENDED: "종료",
  INACTIVE: "중지",
};

const TYPE_LABELS = {
  FIXED_PRICE: "상품별 고정 행사 가격",
  PERCENTAGE: "일괄 할인율",
};

function formatDate(value) {
  if (!value) return "—";
  return String(value).slice(0, 10);
}

export default function PromotionsMaster() {
  const navigate = useNavigate();
  const list = usePagedList("promotions", { path: "/promotions/page" });
  const { rows, loading } = list;
  const loadPromotions = list.reload;
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);

  function openCreate() {
    setForm({ ...EMPTY_FORM });
    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    setForm({
      promotionName: row.promotionName || "",
      promotionType: row.promotionType || "FIXED_PRICE",
      discountRate: row.discountRate ?? "",
      startDate: formatDate(row.startDate),
      endDate: formatDate(row.endDate),
      description: row.description || "",
      isActive: row.isActive || "Y",
    });
    setError("");
    setModal({ mode: "edit", row });
  }

  function closeModal() {
    if (submitting) return;
    setModal(null);
    setError("");
  }

  function updateField(key, value) {
    setForm((current) => ({ ...current, [key]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");

    if (!form.promotionName.trim()) {
      setError("프로모션명을 입력해주세요.");
      return;
    }

    if (!form.startDate || !form.endDate) {
      setError("행사 시작일과 종료일을 입력해주세요.");
      return;
    }

    if (form.endDate < form.startDate) {
      setError("종료일은 시작일보다 빠를 수 없습니다.");
      return;
    }

    if (form.promotionType === "PERCENTAGE") {
      const rate = Number(form.discountRate);

      if (!Number.isFinite(rate) || rate <= 0 || rate > 99.99) {
        setError("할인율은 0% 초과 99.99% 이하로 입력해주세요.");
        return;
      }
    }

    const payload = {
      promotionName: form.promotionName.trim(),
      promotionType: form.promotionType,
      discountRate:
        form.promotionType === "PERCENTAGE"
          ? Number(form.discountRate)
          : null,
      startDate: form.startDate,
      endDate: form.endDate,
      description: form.description.trim(),
      isActive: form.isActive,
    };

    setSubmitting(true);

    try {
      if (modal.mode === "create") {
        await createPromotion(payload);
      } else {
        await updatePromotion(modal.row.promotionId, payload);
      }

      setModal(null);
      await loadPromotions();
    } catch (err) {
      setError(err.message || "프로모션 저장에 실패했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    const confirmed = window.confirm(
      `‘${row.promotionName}’ 프로모션을 삭제할까요? 연결된 행사 상품도 함께 삭제됩니다.`
    );

    if (!confirmed) return;

    setError("");

    try {
      await deletePromotion(row.promotionId);
      await loadPromotions();
    } catch (err) {
      setError(err.message || "프로모션 삭제에 실패했습니다.");
    }
  }

  const fieldStyle = {
    padding: "8px 10px",
    fontSize: 13,
    border: "1px solid var(--border)",
    borderRadius: "var(--radius)",
    background: "var(--bg)",
    color: "var(--ink)",
    width: "100%",
  };

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">이벤트·프로모션</p>
          <h2>상품 할인 프로모션</h2>
          <TableApiInfo table="dim_promotion" api="/api/promotions" note="상품 마스터 기준 행사 가격과 적용 기간을 관리합니다." />
        </div>
      </div>

      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (프로모션명·설명 등)" />
      {list.error && <p role="alert" style={{ color: "var(--rust)", fontSize: 13, marginBottom: 12 }}>{list.error}</p>}

      <HeadActions><button className="btn btn--primary btn--small" onClick={openCreate}>
          + 등록
        </button></HeadActions>

      {error && !modal && (
        <p role="alert" style={{ color: "var(--rust)", fontSize: 13, marginBottom: 12 }}>
          {error}
        </p>
      )}

      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "등록된 프로모션이 없습니다."}</p>
      ) : (
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                <SortTh columnKey="promotionId" {...list.sortProps}>프로모션 ID</SortTh>
                <SortTh columnKey="promotionName" {...list.sortProps}>프로모션명</SortTh>
                <SortTh columnKey="promotionType" {...list.sortProps}>할인 방식</SortTh>
                <SortTh columnKey="discountRate" {...list.sortProps}>할인율</SortTh>
                <SortTh columnKey="startDate" {...list.sortProps}>행사 기간</SortTh>
                <th>상태</th>
                <th style={{ width: 200 }}>작업</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.promotionId}>
                  <td>{row.promotionId}</td>
                  <td>
                    <strong>{row.promotionName}</strong>
                    {row.description && (
                      <div style={{ color: "var(--stone)", fontSize: 11, marginTop: 3 }}>
                        {row.description}
                      </div>
                    )}
                  </td>
                  <td>{TYPE_LABELS[row.promotionType] || row.promotionType}</td>
                  <td>
                    {row.promotionType === "PERCENTAGE" && row.discountRate != null
                      ? `${Number(row.discountRate).toLocaleString("ko-KR")}%`
                      : "상품별 입력"}
                  </td>
                  <td>{formatDate(row.startDate)} ~ {formatDate(row.endDate)}</td>
                  <td>{STATUS_LABELS[row.status] || row.status || "—"}</td>
                  <td>
                    <div style={{ display: "flex", gap: 3 }}>
                      <button
                        type="button"
                        className="btn btn--outline btn--small"
                        style={{ fontSize: 10 }}
                        onClick={() => navigate(`/events/promotions/${row.promotionId}`)}
                      >
                        상품 관리
                      </button>
                      <button
                        type="button"
                        className="btn btn--outline btn--small"
                        style={{ fontSize: 10 }}
                        onClick={() => openEdit(row)}
                      >
                        수정
                      </button>
                      <button
                        type="button"
                        className="btn btn--small"
                        style={{ fontSize: 10, background: "var(--rust)", color: "#fff", border: "none" }}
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
      )}

      <ListPager {...list.pagerProps} />

      {modal && (
        <div className="modal-overlay" onClick={closeModal}>
          <div
            className="modal admin-modal"
            onClick={(event) => event.stopPropagation()}
            style={{ maxWidth: 480 }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create" ? "프로모션 등록" : "프로모션 수정"}
              </h2>
              <button type="button" className="modal__close" onClick={closeModal}>
                ✕
              </button>
            </div>

            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {modal.mode === "edit" && (
                <label className="admin-form__field">
                  <span>프로모션 ID</span>
                  <input
                    type="text"
                    style={fieldStyle}
                    value={modal.row?.promotionId ?? ""}
                    readOnly
                    aria-readonly="true"
                  />
                </label>
              )}

              <label className="admin-form__field">
                <span>프로모션명 *</span>
                <input
                  value={form.promotionName}
                  onChange={(event) => updateField("promotionName", event.target.value)}
                  maxLength={200}
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>할인 방식 *</span>
                <PlainSelect
                  value={form.promotionType}
                  options={PROMOTION_TYPE_OPTIONS}
                  onChange={(next) => updateField("promotionType", next)}
                  disabled={modal.mode === "edit"}
                  required
                />
                {modal.mode === "edit" && (
                  <small>등록된 프로모션의 할인 방식은 변경할 수 없습니다.</small>
                )}
              </label>

              {form.promotionType === "PERCENTAGE" && (
                <label className="admin-form__field">
                  <span>일괄 할인율 (%) *</span>
                  <input
                    type="number"
                    min="0.01"
                    max="99.99"
                    step="0.01"
                    value={form.discountRate}
                    onChange={(event) => updateField("discountRate", event.target.value)}
                    required
                  />
                </label>
              )}

              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
                <label className="admin-form__field">
                  <span>행사 시작일 *</span>
                  <input
                    type="date"
                    value={form.startDate}
                    onChange={(event) => updateField("startDate", event.target.value)}
                    required
                  />
                </label>
                <label className="admin-form__field">
                  <span>행사 종료일 *</span>
                  <input
                    type="date"
                    value={form.endDate}
                    min={form.startDate || undefined}
                    onChange={(event) => updateField("endDate", event.target.value)}
                    required
                  />
                </label>
              </div>

              <label className="admin-form__field">
                <span>설명</span>
                <textarea
                  style={fieldStyle}
                  value={form.description}
                  onChange={(event) => updateField("description", event.target.value)}
                  rows={3}
                  maxLength={5000}
                />
              </label>

              <label className="admin-form__field">
                <span>활성 여부 *</span>
                <PlainSelect
                  value={form.isActive}
                  options={PROMOTION_ACTIVE_OPTIONS}
                  onChange={(next) => updateField("isActive", next)}
                  required
                />
              </label>

              {error && (
                <p role="alert" style={{ color: "var(--rust)", fontSize: 13 }}>
                  {error}
                </p>
              )}

              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={closeModal}>
                  취소
                </button>
                <button type="submit" className="btn btn--primary" disabled={submitting}>
                  {submitting ? "처리 중…" : modal.mode === "create" ? "등록" : "저장"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
