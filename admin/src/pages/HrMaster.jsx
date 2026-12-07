import { deleteConfirmMessage, deleteWithUsageConfirm, masterRowLabel } from "../utils/rowLabel";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { isServerNameKey } from "../config/serverNames";
import { ORG_LEVEL_OPTIONS } from "../config/fieldOptions";
import { useState } from "react";
import { useParams } from "react-router-dom";
import MasterTabs from "../components/MasterTabs";
import TableApiInfo from "../components/TableApiInfo";
import PlainSelect from "../components/PlainSelect";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import { apiFetch } from "../api/client";

const BASE = "/admin/hr";

const HR_TABLES = {
  organizations: "dim_organization",
  positions: "dim_position",
  jobs: "dim_job",
  "leave-policies": "dim_leave_policy",
  "recruit-channels": "dim_recruit_channel",
  "termination-reasons": "dim_termination_reason",
};

const RESOURCES = [
  {
    key: "organizations",
    label: "조직",
    path: `${BASE}/organizations`,
    idField: "orgId",
    nameField: "orgName",
    columns: [
      { key: "orgId", label: "조직 ID" },
      { key: "orgName", label: "조직명" },
      { key: "orgLevel", label: "조직 레벨" },
      { key: "parentOrgId", label: "상위 조직" },
      { key: "orgType", label: "조직 유형" },
    ],
    fields: [
      {
        key: "orgId",
        label: "조직 ID",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "orgName", label: "조직명", required: true },
      {
        key: "orgLevel",
        label: "레벨 (본부/팀)",
        type: "organizationLevel",
        required: true,
      },
      {
        key: "parentOrgId",
        label: "상위 조직",
        type: "parentOrganization",
      },
      { key: "orgType", label: "조직 유형" },
    ],
  },
  {
    key: "positions",
    label: "직급",
    path: `${BASE}/positions`,
    idField: "positionId",
    nameField: "positionName",
    columns: [
      { key: "positionId", label: "직급 ID" },
      { key: "positionName", label: "직급명" },
      { key: "positionLevel", label: "레벨" },
    ],
    fields: [
      {
        key: "positionId",
        label: "직급 ID",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "positionName", label: "직급명", required: true },
      {
        key: "positionLevel",
        label: "레벨 (숫자)",
        required: true,
        type: "number",
      },
    ],
  },
  {
    key: "jobs",
    label: "직무",
    path: `${BASE}/jobs`,
    idField: "jobId",
    nameField: "jobName",
    columns: [
      { key: "jobId", label: "직무 ID" },
      { key: "jobName", label: "직무명" },
    ],
    fields: [
      {
        key: "jobId",
        label: "직무 ID",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "jobName", label: "직무명", required: true },
    ],
  },
  {
    key: "leave-policies",
    label: "연차 부여 기준",
    path: `${BASE}/leave-policies`,
    idField: "policyId",
    columns: [
      { key: "policyId", label: "ID" },
      { key: "minYears", label: "근속 시작(년 이상)" },
      { key: "maxYears", label: "근속 종료(년 미만)" },
      { key: "grantDays", label: "부여일수" },
      { key: "accrualType", label: "발생 방식" },
    ],
    fields: [
      {
        key: "policyId",
        label: "ID",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "minYears", label: "근속 시작 (년 이상)", required: true, type: "number" },
      { key: "maxYears", label: "근속 종료 (년 미만, 비우면 상한 없음)", type: "number" },
      { key: "grantDays", label: "부여일수 (월 단위면 발생 상한)", required: true, type: "number" },
      {
        key: "accrualType",
        label: "발생 방식",
        required: true,
        type: "select",
        options: ["연 단위", "월 단위"],
      },
    ],
  },
  {
    key: "recruit-channels",
    label: "채용 채널",
    path: `${BASE}/recruit-channels`,
    idField: "channelId",
    nameField: "channelName",
    columns: [
      { key: "channelId", label: "채널 ID" },
      { key: "channelName", label: "채널명" },
    ],
    fields: [
      {
        key: "channelId",
        label: "채널 ID",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "channelName", label: "채널명", required: true },
    ],
  },
  {
    key: "termination-reasons",
    label: "퇴직 사유",
    path: `${BASE}/termination-reasons`,
    idField: "reasonCode",
    nameField: "reasonName",
    columns: [
      { key: "reasonCode", label: "사유 코드" },
      { key: "reasonName", label: "사유명" },
      { key: "category", label: "구분" },
    ],
    fields: [
      {
        key: "reasonCode",
        label: "사유 코드",
        readonlyOnEdit: true,
        hideOnCreate: true,
        generatedId: true,
      },
      { key: "reasonName", label: "사유명", required: true },
      {
        key: "category",
        label: "구분 (자발/비자발)",
        required: true,
      },
    ],
  },
];

export default function HrMaster() {
  const { tab: tabParam } = useParams();
  const resource = RESOURCES.find((r) => r.key === tabParam) ?? RESOURCES[0];

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">인사(HR)</p>
          <h2>마스터 데이터 관리</h2>
          <TableApiInfo table={HR_TABLES[resource.key]} api={`/api${resource.path}`} />
        </div>
      </div>

      <MasterTabs base="/hr/master" tabs={RESOURCES} active={resource.key} />
      <HrTable key={resource.key} resource={resource} />
    </div>
  );
}

function HrTable({ resource }) {
  const list = usePagedList(resource.path, { path: resource.path });
  const { rows, loading, page } = list;
  const loadPage = list.goPage;
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function openCreate() {
    const init = {};

    resource.fields.forEach((field) => {
      init[field.key] = "";
    });

    if (resource.key === "organizations") {
      init.orgLevel = "본부";
      init.parentOrgId = "";
    }

    setForm(init);
    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(row) {
    const nextForm = { ...row };

    if (resource.key === "organizations") {
      nextForm.parentOrgId =
        row.parentOrgId == null
          ? ""
          : String(row.parentOrgId);
    }

    setForm(nextForm);
    setError("");
    setModal({ mode: "edit", data: row });
  }

  async function handleSubmit(e) {
    e.preventDefault();

    setSubmitting(true);
    setError("");

    try {
      const payload = { ...form };

      // 조직은 본부/팀 규칙에 맞춰 상위 조직 FK를 구성합니다.
      if (resource.key === "organizations") {
        if (form.orgLevel === "팀" && !form.parentOrgId) {
          setError("팀은 상위 본부를 반드시 선택해야 합니다.");
          return;
        }

        if (form.orgLevel === "본부") {
          payload.parentOrgId = null;
        } else {
          payload.parentOrgId = Number(form.parentOrgId);
        }

        // 조직 PK는 DB에서 자동 생성됩니다.
        // 조직 유형(orgType)은 일반 텍스트로 전달합니다.
        delete payload.orgId;
      }

      // 직무 ID는 DB에서 자동 생성됩니다.
      if (resource.key === "jobs") {
        delete payload.jobId;
      }

      // 직급 ID는 DB에서 자동 생성됩니다.
      // 수정 시 ID는 URL 경로로 전달합니다.
      if (resource.key === "positions") {
        delete payload.positionId;

        payload.positionLevel =
          form.positionLevel === ""
            ? null
            : Number(form.positionLevel);
      }

      // 연차 부여 기준 ID는 DB에서 자동 생성되고, 숫자 필드는 변환합니다.
      // 근속 종료 연수를 비우면 상한 없음(null)입니다.
      if (resource.key === "leave-policies") {
        delete payload.policyId;

        payload.minYears = Number(form.minYears);
        payload.maxYears =
          form.maxYears === "" || form.maxYears == null
            ? null
            : Number(form.maxYears);
        payload.grantDays = Number(form.grantDays);
      }

      // 채용 채널 ID는 서버에서 CH001 형식으로 자동 생성합니다.
      // 수정 시 기존 ID는 URL 경로로 전달합니다.
      if (resource.key === "recruit-channels") {
        delete payload.channelId;
      }

      // 퇴직 사유 코드는 서버에서 TR001 형식으로 자동 생성합니다.
      // 수정 시 기존 코드는 URL 경로로 전달합니다.
      if (resource.key === "termination-reasons") {
        delete payload.reasonCode;
      }

      let res;

      if (modal.mode === "create") {
        res = await apiFetch(resource.path, {
          method: "POST",
          body: JSON.stringify(payload),
        });
      } else {
        const id = form[resource.idField];

        res = await apiFetch(`${resource.path}/${id}`, {
          method: "PUT",
          body: JSON.stringify(payload),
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

    if (!window.confirm(deleteConfirmMessage(row, id, undefined, masterRowLabel(resource, row)))) {
      return;
    }

    const res = await deleteWithUsageConfirm(`${resource.path}/${id}`);
    if (res === null) return;

    if (res.ok || res.status === 204) {
      await loadPage(page);
    } else {
      const data = await res.json().catch(() => ({}));
      alert(data.message || "삭제 실패");
    }
  }

  function renderField(field) {
    if (resource.key !== "organizations") {
      return null;
    }

    if (field.key === "orgLevel") {
      return (
        <PlainSelect
          value={form.orgLevel ?? "본부"}
          options={ORG_LEVEL_OPTIONS}
          onChange={(orgLevel) => {
            setForm((prev) => ({
              ...prev,
              orgLevel,
              parentOrgId:
                orgLevel === "본부"
                  ? ""
                  : prev.parentOrgId,
            }));
          }}
          required
        />
      );
    }

    if (field.key === "parentOrgId") {
      if (form.orgLevel === "본부") {
        return (
          <div
            style={{
              padding: "8px 10px",
              border: "1px solid var(--border)",
              borderRadius: 6,
              color: "#777",
              background: "#f7f7f5",
            }}
          >
            상위 조직 없음
          </div>
        );
      }

      return (
        <SearchableSelect
          value={form.parentOrgId ?? ""}
          source={referenceSource("parentOrgId")}
          onChange={(next) =>
            setForm((prev) => ({
              ...prev,
              parentOrgId: next,
            }))
          }
          placeholder="상위 본부를 검색하세요"
          required={form.orgLevel === "팀"}
        />
      );
    }

    return null;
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
        <p className="data-table-page__loading">
          불러오는 중…
        </p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">
          {list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}
        </p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  {resource.columns.map((column) => (
                    <SortTh key={column.key} columnKey={column.key} sortable={!isServerNameKey(column.key)} {...list.sortProps}>{column.label}</SortTh>
                  ))}
                  <th style={{ width: 100 }}>작업</th>
                </tr>
              </thead>

              <tbody>
                {rows.map((row, index) => (
                  <tr key={row[resource.idField] ?? index}>
                    {resource.columns.map((column) => {
                      if (
                        resource.key === "organizations" &&
                        column.key === "parentOrgId"
                      ) {
                        return (
                          <td key={column.key}>
                            {row.parentOrgId == null
                              ? "—"
                              : row.parentOrgName || row.parentOrgId}
                          </td>
                        );
                      }

                      return (
                        <td key={column.key}>
                          {row[column.key] ?? "—"}
                        </td>
                      );
                    })}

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
            style={{ maxWidth: 480 }}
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
                .filter(
                  (field) =>
                    !(
                      modal.mode === "create" &&
                      field.hideOnCreate
                    )
                )
                .map((field) => (
                  <label
                    key={field.key}
                    className="admin-form__field"
                  >
                    <span>
                      {field.label}
                      {(field.required || (field.key === "parentOrgId" && form.orgLevel === "팀")) && " *"}
                    </span>

                    {field.type === "organizationLevel" ||
                    field.type === "parentOrganization" ? (
                      renderField(field)
                    ) : field.type === "select" ? (
                      <PlainSelect
                        value={form[field.key] ?? ""}
                        options={field.options.map((option) => ({ value: String(option), label: String(option) }))}
                        onChange={(next) =>
                          setForm((prev) => ({
                            ...prev,
                            [field.key]: next,
                          }))
                        }
                        required={field.required}
                      />
                    ) : (
                      <input
                        type={field.type || "text"}
                        value={form[field.key] ?? ""}
                        onChange={(e) =>
                          setForm((prev) => ({
                            ...prev,
                            [field.key]: e.target.value,
                          }))
                        }
                        required={field.required}
                        disabled={
                          modal.mode === "edit" &&
                          field.readonlyOnEdit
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
