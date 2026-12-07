import { deleteConfirmMessage, deleteWithUsageConfirm } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { isServerNameKey } from "../config/serverNames";
import { kstNow } from "../utils/kstDate";
import { useState } from "react";
import { apiFetch } from "../api/client";
import EmployeeSelect from "../components/EmployeeSelect";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";

const RESOURCE = {
  key: "dim-sales-org",
  label: "영업 조직",
  idField: "salesOrgId",
  columns: [
    { key: "salesOrgId", label: "영업 조직 ID" },
    { key: "orgId", label: "조직" },
    { key: "managerEmployeeId", label: "담당자" },
  ],
  fields: [
    {
      key: "salesOrgId",
      label: "영업 조직 ID",
      hideOnCreate: true,
      readonlyOnEdit: true,
      generatedId: true,
    },
    {
      key: "orgId",
      label: "조직",
      required: true,
      type: "organization",
    },
    {
      key: "managerEmployeeId",
      label: "담당자 사번",
      required: true,
    },
  ],
};

export default function SalesOrgTable() {
  const list = usePagedList(RESOURCE.key);
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() {
    const init = {};

    RESOURCE.fields.forEach((field) => {
      init[field.key] = "";
    });

    setForm(init);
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
      const now = kstNow();

      const payload = {
        ...form,
        orgId: Number(form.orgId),
        createdAt: now,
        updatedAt: now,
      };
      // 영업 조직 ID는 DB에서 자동 생성되므로 요청 본문에 포함하지 않습니다.
      delete payload.salesOrgId;

      const res = modal.mode === "create"
        ? await apiFetch(`/${RESOURCE.key}`, {
            method: "POST",
            body: JSON.stringify(payload),
          })
        : await apiFetch(`/${RESOURCE.key}/${form[RESOURCE.idField]}`, {
            method: "PUT",
            body: JSON.stringify(payload),
          });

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
    const id = row[RESOURCE.idField];

    if (!window.confirm(deleteConfirmMessage(row, id, RESOURCE.label, row.orgName || row.orgId))) {
      return;
    }

    const res = await deleteWithUsageConfirm(`/${RESOURCE.key}/${id}`);
    if (res === null) return;

    if (res.ok || res.status === 204) {
      await loadPage(page);
    } else {
      const data = await res.json().catch(() => ({}));
      alert(data.message || "삭제 실패");
    }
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
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                {RESOURCE.columns.map((column) => (
              <SortTh key={column.key} columnKey={column.key} sortable={!isServerNameKey(column.key)} {...list.sortProps}>{column.label}</SortTh>
            ))}
                <th style={{ width: 100 }}>작업</th>
              </tr>
            </thead>

            <tbody>
              {rows.map((row) => (
                <tr key={row.salesOrgId}>
                  {RESOURCE.columns.map((column) => (
                    <td key={column.key}>
                      {column.key === "orgId"
                        ? (row.orgName || row.orgId || "—")
                        : column.key === "managerEmployeeId"
                        ? (row.managerEmployeeName || row.managerEmployeeId || "—")
                        : row[column.key] ?? "—"}
                    </td>
                  ))}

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
                          border: "none",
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
      )}

      <ListPager {...list.pagerProps} />

      {modal && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={(e) => e.stopPropagation()}
            style={{ maxWidth: 440 }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create"
                  ? "영업 조직 등록"
                  : "영업 조직 수정"}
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
              {RESOURCE.fields.filter((field) => !(modal.mode === "create" && field.hideOnCreate)).map((field) => (
                <label
                  key={field.key}
                  className="admin-form__field"
                >
                  <span>{field.label}{field.required && " *"}</span>

                  {field.type === "organization" ? (
                    <SearchableSelect
                      value={form.orgId == null ? "" : String(form.orgId)}
                      source={referenceSource("orgId")}
                      onChange={(next) => setForm((prev) => ({ ...prev, orgId: next }))}
                      placeholder="조직을 검색하세요"
                      required={field.required}
                    />
                  ) : field.key === "managerEmployeeId" ? (
                    <EmployeeSelect
                      value={form.managerEmployeeId}
                      onChange={(value) =>
                        setForm((prev) => ({ ...prev, managerEmployeeId: value }))
                      }
                      required={field.required}
                    />
                  ) : (
                    <input
                      type="text"
                      value={form[field.key] ?? ""}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          [field.key]: e.target.value,
                        }))
                      }
                      required={field.required}
                      disabled={
                        modal.mode === "edit" && field.readonlyOnEdit
                      }
                    />
                  )}
                </label>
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
