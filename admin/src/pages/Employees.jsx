import { kstToday } from "../utils/kstDate";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import TableApiInfo from "../components/TableApiInfo";
import PlainSelect from "../components/PlainSelect";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import { GENDER_OPTIONS } from "../config/fieldOptions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { useAdminAuth } from "../context/AdminAuthContext";

import {
  createEmployee,
  updateEmployee,
  terminateEmployee,
  deleteEmployee,
} from "../api/client";
import { ROLE, ROLES, ROLE_LABELS } from "../config/roles";

const emptyCreateForm = {
  email: "",
  password: "",
  name: "",
  birthDate: "",
  gender: "",
  role: "STAFF",
  orgId: "",
  positionId: "",
  jobId: "",
  checkInStandard: "",
};

function dateLabel(value) {
  return value
    ? new Date(value).toLocaleDateString("ko-KR")
    : "—";
}

export default function Employees() {
  const navigate = useNavigate();
  const { admin } = useAdminAuth();

  const isSuperAdmin = admin?.role === ROLE.SUPER_ADMIN;

  const [statusFilter, setStatusFilter] = useState("active");
  // 서버에서 한 페이지만 가져온다(검색어·재직 상태·정렬·페이지 크기 포함).
  const list = usePagedList("admin/employees/page", { path: "/admin/employees/page", extraParams: { status: statusFilter === "all" ? "" : statusFilter } });
  const { rows: visibleAccounts, loading } = list;
  const loadAccounts = list.reload;
  const [showForm, setShowForm] = useState(false);

  const [form, setForm] = useState(emptyCreateForm);
  const [editing, setEditing] = useState(null);
  const [terminating, setTerminating] = useState(null);

  const [terminationForm, setTerminationForm] = useState({
    resignDate: kstToday(),
    reasonCode: "",
  });

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  function update(key, value) {
    setForm((f) => ({
      ...f,
      [key]: value,
    }));
  }

  // =====================================================
  // 직원 등록
  // =====================================================

  async function submit(e) {
    e.preventDefault();

    if (!form.orgId || !form.positionId || !form.jobId) {
      setError("조직, 직급, 직무를 모두 선택해주세요.");
      return;
    }

    setSubmitting(true);
    setError("");
    setSuccess("");

    try {
      await createEmployee({
        ...form,
        orgId: Number(form.orgId),
        positionId: Number(form.positionId),
        jobId: Number(form.jobId),
        birthDate: form.birthDate || null,
        gender: form.gender || null,
      });

      setSuccess(
        `${form.name}(${form.email}) 계정이 생성되었습니다.`
      );

      setForm(emptyCreateForm);
      setShowForm(false);

      await loadAccounts();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  // =====================================================
  // 직원 정보 수정 시작
  // =====================================================

  function beginEdit(employee) {
    setEditing({
      employeeId: employee.employeeId,
      name: employee.name || "",
      email: employee.email || "",
      birthDate: employee.birthDate
        ? String(employee.birthDate).slice(0, 10)
        : "",
      gender: employee.gender || "",
      role: employee.role || "STAFF",
      orgId: employee.orgId != null ? String(employee.orgId) : "",
      positionId: employee.positionId != null
        ? String(employee.positionId)
        : "",
      jobId: employee.jobId != null ? String(employee.jobId) : "",
      checkInStandard: employee.checkInStandard
        ? String(employee.checkInStandard).slice(0, 5)
        : "",
    });

    setError("");
    setSuccess("");
  }

  // =====================================================
  // 직원 정보 수정 저장
  // =====================================================

  async function saveEdit(e) {
    e.preventDefault();

    setSubmitting(true);
    setError("");

    try {
      await updateEmployee(editing.employeeId, {
        name: editing.name,
        email: editing.email,
        role: editing.role,
        orgId: editing.orgId === "" ? null : Number(editing.orgId),
        positionId: editing.positionId === ""
          ? null
          : Number(editing.positionId),
        jobId: editing.jobId === "" ? null : Number(editing.jobId),
        birthDate: editing.birthDate || null,
        gender: editing.gender,
        checkInStandard: editing.checkInStandard || null,
      });

      setSuccess(
        `${editing.name} 직원 정보가 수정되었습니다.`
      );

      setEditing(null);
      await loadAccounts();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  // =====================================================
  // 직원 퇴사 처리
  // =====================================================

  async function saveTermination(e) {
    e.preventDefault();

    if (!terminating) return;

    setSubmitting(true);
    setError("");

    try {
      await terminateEmployee(
        terminating.employeeId,
        {
          resignDate: terminationForm.resignDate,
          reasonCode: terminationForm.reasonCode || null,
        }
      );

      setSuccess(
        `${terminating.name} 직원이 퇴사 처리되었습니다.`
      );

      setTerminating(null);
      await loadAccounts();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  // =====================================================
  // 직원 완전 삭제
  // =====================================================

  async function removeEmployee(employee) {
    const confirmed = window.confirm(
      `${employee.name} 직원 계정을 완전히 삭제할까요? 연결된 업무/인사 이력이 있으면 삭제가 차단됩니다.`
    );

    if (!confirmed) return;

    setError("");
    setSuccess("");

    try {
      await deleteEmployee(employee.employeeId);

      setSuccess(
        `${employee.name} 직원 계정이 삭제되었습니다.`
      );

      await loadAccounts();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="data-table-page">

      {/* 페이지 제목 */}
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            인사(HR)
          </p>

          <h2>직원</h2>

          <TableApiInfo
            table={["sys_login_account", "dim_employee"]}
            api="/api/admin/employees"
          />
        </div>

        {isSuperAdmin && (
          <button
            className="btn btn--primary btn--small"
            onClick={() => {
              setShowForm(true);
              setError("");
              setSuccess("");
            }}
          >
            + 등록
          </button>
        )}
      </div>

      {/* 성공 메시지 */}
      {success && (
        <div
          className="connection-banner"
          style={{
            background: "#EAF0EA",
            color: "#2E5E2E",
            marginBottom: 16,
          }}
        >
          {success}
        </div>
      )}

      {/* 오류 메시지 */}
      {error && (
        <div
          className="connection-banner"
          style={{
            background: "#FBEDEC",
            color: "#8B2F27",
            marginBottom: 16,
          }}
        >
          {error}
        </div>
      )}

      {/* ================================================= */}
      {/* 직원 등록 폼 */}
      {/* ================================================= */}

      {showForm && isSuperAdmin && (
        <div className="employee-form-wrap">
          <h3>신규 직원 계정 등록</h3>

          <form onSubmit={submit} className="employee-form">

            <label>
              이름 *
              <input
                value={form.name}
                onChange={(e) =>
                  update("name", e.target.value)
                }
                required
              />
            </label>

            <label>
              생년월일
              <input
                type="date"
                value={form.birthDate}
                onChange={(e) =>
                  update("birthDate", e.target.value)
                }
              />
            </label>

            <label>
              성별
              <PlainSelect
                value={form.gender ?? ""}
                options={GENDER_OPTIONS}
                onChange={(next) => update("gender", next)}
                placeholder="선택 안 함"
              />
            </label>

            <label>
              이메일 *
              <input
                type="email"
                value={form.email}
                onChange={(e) =>
                  update("email", e.target.value)
                }
                required
              />
            </label>

            <label>
              비밀번호 *
              <input
                type="password"
                value={form.password}
                onChange={(e) =>
                  update("password", e.target.value)
                }
                required
              />
            </label>

            <label>
              조직 *
              <SearchableSelect
                value={form.orgId ?? ""}
                source={referenceSource("orgId")}
                onChange={(next) => update("orgId", next)}
                placeholder="조직을 검색하세요"
                required
              />
            </label>

            <label>
              직급 *
              <SearchableSelect
                value={form.positionId ?? ""}
                source={referenceSource("positionId")}
                onChange={(next) => update("positionId", next)}
                placeholder="직급을 검색하세요"
                required
              />
            </label>

            <label>
              직무 *
              <SearchableSelect
                value={form.jobId ?? ""}
                source={referenceSource("jobId")}
                onChange={(next) => update("jobId", next)}
                placeholder="직무를 검색하세요"
                required
              />
            </label>

            <label>
              역할
              <PlainSelect
                value={form.role ?? ""}
                options={ROLES.map((role) => ({ value: String(role.value), label: `${role.label} (${role.value})` }))}
                onChange={(next) => update("role", next)}
                required
              />
            </label>

            <label>
              출근 기준 시간
              <input
                type="time"
                value={form.checkInStandard}
                onChange={(e) =>
                  update("checkInStandard", e.target.value)
                }
              />
            </label>

            <div className="employee-form__actions">
              <button
                type="submit"
                className="btn btn--primary"
                disabled={submitting}
              >
                {submitting ? "처리 중…" : "등록"}
              </button>

              <button
                type="button"
                className="btn"
                onClick={() => {
                  setShowForm(false);
                  setError("");
                }}
              >
                취소
              </button>
            </div>

          </form>
        </div>
      )}

      {/* ================================================= */}
      {/* 직원 수정 폼 */}
      {/* ================================================= */}

      {editing && (
        <div className="employee-form-wrap">

          <h3>
            직원 정보 수정
          </h3>

          <form onSubmit={saveEdit} className="employee-form">

            {/* 사원번호: 수정 시에만 표시, 변경 불가 */}
            <label>
              사원번호 (변경 불가)
              <input
                value={editing.employeeId}
                readOnly
                aria-readonly="true"
              />
            </label>

            <label>
              이름 *
              <input
                value={editing.name}
                onChange={(e) =>
                  setEditing((v) => ({
                    ...v,
                    name: e.target.value,
                  }))
                }
                required
              />
            </label>

            <label>
              생년월일
              <input
                type="date"
                value={editing.birthDate}
                onChange={(e) =>
                  setEditing((v) => ({
                    ...v,
                    birthDate: e.target.value,
                  }))
                }
              />
            </label>

            <label>
              성별
              <PlainSelect
                value={editing.gender ?? ""}
                options={GENDER_OPTIONS}
                onChange={(next) => setEditing((v) => ({ ...v, gender: next }))}
                placeholder="선택 안 함"
              />
            </label>

            <label>
              이메일 *
              <input
                type="email"
                value={editing.email}
                onChange={(e) =>
                  setEditing((v) => ({
                    ...v,
                    email: e.target.value,
                  }))
                }
                required
              />
            </label>

            <label>
              조직 *
              <SearchableSelect
                value={editing.orgId ?? ""}
                source={referenceSource("orgId")}
                onChange={(next) => setEditing((v) => ({ ...v, orgId: next }))}
                placeholder="조직을 검색하세요"
                required
              />
            </label>

            <label>
              직급 *
              <SearchableSelect
                value={editing.positionId ?? ""}
                source={referenceSource("positionId")}
                onChange={(next) => setEditing((v) => ({ ...v, positionId: next }))}
                placeholder="직급을 검색하세요"
                required
              />
            </label>

            <label>
              직무 *
              <SearchableSelect
                value={editing.jobId ?? ""}
                source={referenceSource("jobId")}
                onChange={(next) => setEditing((v) => ({ ...v, jobId: next }))}
                placeholder="직무를 검색하세요"
                required
              />
            </label>

            <label>
              역할
              <PlainSelect
                value={editing.role ?? ""}
                options={ROLES.map((role) => ({ value: String(role.value), label: `${role.label} (${role.value})` }))}
                onChange={(next) => setEditing((v) => ({ ...v, role: next }))}
                required
              />
            </label>

            <label>
              출근 기준 시간
              <input
                type="time"
                value={editing.checkInStandard}
                onChange={(e) =>
                  setEditing((v) => ({
                    ...v,
                    checkInStandard: e.target.value,
                  }))
                }
              />
            </label>

            <div className="employee-form__actions">
              <button
                type="submit"
                className="btn btn--primary"
                disabled={submitting}
              >
                {submitting ? "저장 중…" : "저장"}
              </button>

              <button
                type="button"
                className="btn"
                onClick={() => setEditing(null)}
              >
                취소
              </button>
            </div>

          </form>
        </div>
      )}

      {/* ================================================= */}
      {/* 직원 퇴사 처리 폼 */}
      {/* ================================================= */}

      {terminating && (
        <div className="employee-form-wrap">

          <h3>
            퇴사 처리 — {terminating.name}
          </h3>

          <form
            onSubmit={saveTermination}
            className="employee-form"
          >

            <label>
              퇴사일 *
              <input
                type="date"
                value={terminationForm.resignDate}
                onChange={(e) =>
                  setTerminationForm((v) => ({
                    ...v,
                    resignDate: e.target.value,
                  }))
                }
                required
              />
            </label>

            <label>
              퇴직 사유
              <SearchableSelect
                value={terminationForm.reasonCode ?? ""}
                source={referenceSource("reasonCode")}
                onChange={(next) => setTerminationForm((v) => ({ ...v, reasonCode: next }))}
                placeholder="— 선택 안 함 —"
              />
            </label>

            <div className="employee-form__actions">
              <button
                type="submit"
                className="btn btn--primary"
                disabled={submitting}
              >
                퇴사 확정
              </button>

              <button
                type="button"
                className="btn"
                onClick={() => setTerminating(null)}
              >
                취소
              </button>
            </div>

          </form>
        </div>
      )}

      {/* ================================================= */}
      {/* 직원 목록 테이블 */}
      {/* ================================================= */}

      <div style={{ display: "flex", gap: 6, marginBottom: 12 }}>
        {[
          { key: "active", label: "재직" },
          { key: "resigned", label: "퇴사" },
          { key: "all", label: "전체" },
        ].map((opt) => (
          <button
            key={opt.key}
            type="button"
            className={"btn btn--small " + (statusFilter === opt.key ? "btn--primary" : "btn--outline")}
            onClick={() => setStatusFilter(opt.key)}
          >
            {opt.label}
          </button>
        ))}
      </div>

      <ListToolbar {...list.toolbarProps} placeholder="직원 ID·이름 검색" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}

      {loading ? (
        <p className="data-table-page__loading">
          불러오는 중…
        </p>
      ) : (
        <div className="data-table-wrap">

          <table>
            <thead>
              <tr>
                <SortTh columnKey="employeeId" {...list.sortProps}>직원 ID</SortTh>
                <SortTh columnKey="name" {...list.sortProps}>이름</SortTh>
                <th>이메일</th>
                <th>역할</th>
                <th>상태</th>
                <th>마지막 로그인</th>

                {isSuperAdmin && <th>관리</th>}
              </tr>
            </thead>

            <tbody>
              {visibleAccounts.length === 0 ? (
                <tr>
                  <td
                    colSpan={isSuperAdmin ? 7 : 6}
                    style={{
                      textAlign: "center",
                      color: "var(--stone)",
                    }}
                  >
                    {list.filtered ? "검색 결과가 없습니다." : statusFilter === "resigned" ? "퇴사한 직원이 없습니다." : "등록된 직원 계정이 없습니다."}
                  </td>
                </tr>
              ) : (
                visibleAccounts.map((a) => {
                  const resigned = Boolean(a.resignDate);

                  const active =
                    a.status === "활성" && !resigned;

                  return (
                    <tr key={a.employeeId}>
                      <td>{a.employeeId || "—"}</td>
                      <td>
                        {a.name || a.employeeId}
                      </td>

                      <td>
                        {a.email}
                      </td>

                      <td>
                        {ROLE_LABELS[a.role] || a.role || "—"}
                      </td>

                      <td>
                        {resigned
                          ? `퇴사 (${dateLabel(a.resignDate)})`
                          : a.status}
                      </td>

                      <td>
                        {a.lastLoginAt
                          ? new Date(a.lastLoginAt).toLocaleString("ko-KR")
                          : "—"}
                      </td>

                      {isSuperAdmin && (
                        <td>
                          <div
                            style={{
                              display: "flex",
                              gap: 6,
                              flexWrap: "wrap",
                            }}
                          >

                            <button
                              className="btn btn--outline btn--small"
                              onClick={() =>
                                navigate(
                                  `/hr/employees/${encodeURIComponent(a.employeeId)}`
                                )
                              }
                            >
                              상세
                            </button>

                            {active && (
                              <button
                                className="btn btn--outline btn--small"
                                onClick={() => beginEdit(a)}
                              >
                                수정
                              </button>
                            )}

                            {active && (
                              <button
                                className="btn btn--outline btn--small"
                                onClick={() => {
                                  setTerminating(a);

                                  setTerminationForm({
                                    resignDate: kstToday(),
                                    reasonCode: "",
                                  });
                                }}
                              >
                                퇴사
                              </button>
                            )}

                            <button
                              className="btn btn--small"
                              style={{
                                fontSize: 11,
                                background: "var(--rust)",
                                color: "#fff",
                                border: "none",
                              }}
                              onClick={() => removeEmployee(a)}
                            >
                              삭제
                            </button>

                          </div>
                        </td>
                      )}
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>

        </div>
      )}

      <ListPager {...list.pagerProps} />

    </div>
  );
}
