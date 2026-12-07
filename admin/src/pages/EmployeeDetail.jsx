import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { getEmployeeDetail } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import { ROLE_LABELS } from "../config/roles";
import { useLeaveBalance } from "../hooks/useLeaveBalance";

const TABS = [
  { key: "info", label: "기본정보" },
  { key: "employment", label: "인사 이력" },
  { key: "attendance", label: "근태" },
  { key: "leaves", label: "휴가" },
  { key: "overtime", label: "초과근무" },
  { key: "training", label: "교육" },
  { key: "benefits", label: "복지" },
  { key: "bonuses", label: "상여" },
  { key: "evaluations", label: "성과 평가" },
  { key: "recruitment", label: "채용" },
  { key: "schedules", label: "매장 근무" },
];

function display(value) {
  return value === null || value === undefined || value === ""
    ? "—"
    : value;
}

function formatDate(value) {
  if (!value) return "—";

  const date = String(value).slice(0, 10);
  const parts = date.split("-");

  if (parts.length !== 3) return value;

  return `${parts[0]}. ${parts[1]}. ${parts[2]}.`;
}

function formatDateTime(value) {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) return value;

  return date.toLocaleString("ko-KR");
}

// 지각 판정에 쓰이는 출근 기준 시간. 직원에게 지정하지 않았으면 서버 기본값(09:00)을 쓴다.
function formatCheckInStandard(value) {
  return value ? String(value).slice(0, 5) : "09:00 (기본값)";
}

function formatGender(value) {
  if (value === "M" || value === "남") return "남성";
  if (value === "F" || value === "여") return "여성";

  return display(value);
}

const PROFILE_FIELD_LABELS = {
  name: "이름",
  birthDate: "생년월일",
  gender: "성별",
  email: "이메일",
  role: "역할",
  checkInStandard: "출근 기준 시간",
};

// 정보 변경 이력의 값을 항목별 표시 형식으로 변환
function formatProfileValue(fieldName, value) {
  if (value === null || value === undefined || value === "") return "—";

  if (fieldName === "birthDate") return formatDate(value);
  if (fieldName === "gender") return formatGender(value);
  if (fieldName === "role") return ROLE_LABELS[value] || value;
  if (fieldName === "checkInStandard") return String(value).slice(0, 5);

  return value;
}

function InfoItem({ label, value }) {
  return (
    <div
      style={{
        padding: "13px 15px",
        border: "1px solid var(--line)",
        borderRadius: "var(--radius)",
        background: "var(--panel)",
        minWidth: 0,
      }}
    >
      <div
        style={{
          fontSize: 11,
          color: "var(--stone)",
          marginBottom: 7,
        }}
      >
        {label}
      </div>

      <div
        style={{
          fontSize: 13,
          fontWeight: 600,
          color: "var(--ink)",
          overflowWrap: "anywhere",
        }}
      >
        {display(value)}
      </div>
    </div>
  );
}

function Section({ title, children }) {
  return (
    <section className="panel" style={{ marginBottom: 18 }}>
      <h2>{title}</h2>
      {children}
    </section>
  );
}

function RecordTable({ columns, rows }) {
  if (!rows || rows.length === 0) {
    return (
      <p
        className="data-table-page__loading"
        style={{ padding: "30px 0", textAlign: "center" }}
      >
        등록된 데이터가 없습니다.
      </p>
    );
  }

  return (
    <div className="data-table-wrap">
      <table>
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column.key}>{column.label}</th>
            ))}
          </tr>
        </thead>

        <tbody>
          {rows.map((row, index) => (
            <tr
              key={
                row.historyId ||
                row.attendanceId ||
                row.leaveId ||
                row.overtimeId ||
                row.trainingId ||
                row.benefitId ||
                row.bonusId ||
                row.evalId ||
                row.recruitmentId ||
                row.scheduleId ||
                index
              }
            >
              {columns.map((column) => (
                <td key={column.key}>
                  {column.render
                    ? column.render(row[column.key], row)
                    : display(row[column.key])}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function EmployeeDetail() {
  const { employeeId } = useParams();
  const navigate = useNavigate();

  const [activeTab, setActiveTab] = useState("info");
  const [employeeData, setEmployeeData] = useState(null);
  const [loading, setLoading] = useState(true);
  const { balance: leaveBalance } = useLeaveBalance(employeeId);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;

    async function loadEmployee() {
      setLoading(true);
      setError("");

      try {
        const detail = await getEmployeeDetail(employeeId);

        if (!cancelled) {
          setEmployeeData(detail);
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err.message || "직원 정보를 불러오지 못했습니다."
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    loadEmployee();

    return () => {
      cancelled = true;
    };
  }, [employeeId]);

  const employee = employeeData?.employee;
  const account = employeeData?.account;

  const isResigned = Boolean(employee?.resignDate);

  return (
    <div className="data-table-page">

      {/* 페이지 상단 */}
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            <button
              onClick={() => navigate("/hr/employees")}
              style={{
                background: "none",
                border: "none",
                cursor: "pointer",
                color: "var(--stone)",
                fontSize: 12,
                padding: 0,
              }}
            >
              ← 직원 목록
            </button>
          </p>

          <h2>직원 상세정보</h2>

          <TableApiInfo
            table={["sys_login_account", "dim_employee"]}
            api="/api/admin/employees/{employeeId}"
            note={`직원 ID: ${employeeId}`}
          />
        </div>
      </div>

      {error && (
        <div
          className="connection-banner"
          style={{
            background: "#FBEDEC",
            color: "#8B2F27",
          }}
        >
          {error}
        </div>
      )}

      {loading ? (
        <p className="data-table-page__loading">
          직원 정보를 불러오는 중…
        </p>
      ) : employeeData && employee ? (
        <>
          {/* 직원 요약 정보 */}
          <section
            className="panel"
            style={{
              marginBottom: 20,
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              flexWrap: "wrap",
              gap: 16,
            }}
          >
            <div>
              <h2
                style={{
                  fontSize: 20,
                  marginBottom: 8,
                }}
              >
                {display(employee.name)}
              </h2>

              <p
                style={{
                  fontSize: 12,
                  color: "var(--stone)",
                  margin: 0,
                }}
              >
                {employee.employeeId}
                {" · "}
                {display(employeeData.organization?.orgName)}
                {" · "}
                {display(employeeData.position?.positionName)}
              </p>
            </div>

            <span
              style={{
                padding: "6px 12px",
                fontSize: 11,
                fontWeight: 600,
                borderRadius: "var(--radius)",
                background: isResigned ? "#FBEDEC" : "#EAF0EA",
                color: isResigned ? "var(--rust)" : "var(--spruce)",
              }}
            >
              {isResigned ? "퇴사" : "재직"}
            </span>
          </section>

          {/* 상세정보 탭 */}
          <div className="hr-tabs" style={{ flexWrap: "wrap" }}>
            {TABS.map((tab) => (
              <button
                key={tab.key}
                className={activeTab === tab.key ? "is-active" : ""}
                onClick={() => setActiveTab(tab.key)}
              >
                {tab.label}
              </button>
            ))}
          </div>

          {/* 기본정보 */}
          {activeTab === "info" && (
            <>
              <Section title="직원 기본정보">
                <div
                  style={{
                    display: "grid",
                    gridTemplateColumns:
                      "repeat(auto-fit, minmax(190px, 1fr))",
                    gap: 10,
                  }}
                >
                  <InfoItem
                    label="사원번호"
                    value={employee.employeeId}
                  />

                  <InfoItem
                    label="이름"
                    value={employee.name}
                  />

                  <InfoItem
                    label="생년월일"
                    value={formatDate(employee.birthDate)}
                  />

                  <InfoItem
                    label="성별"
                    value={formatGender(employee.gender)}
                  />

                  <InfoItem
                    label="입사일"
                    value={formatDate(employee.joinDate)}
                  />

                  <InfoItem
                    label="퇴사일"
                    value={formatDate(employee.resignDate)}
                  />

                  <InfoItem
                    label="고용 형태"
                    value={employee.employmentType}
                  />

                  <InfoItem
                    label="출근 기준 시간"
                    value={formatCheckInStandard(employee.checkInStandard)}
                  />
                </div>
              </Section>

              <Section title="연차 현황">
                <div
                  style={{
                    display: "grid",
                    gridTemplateColumns:
                      "repeat(auto-fit, minmax(190px, 1fr))",
                    gap: 10,
                  }}
                >
                  <InfoItem
                    label="근속연차"
                    value={leaveBalance ? `${leaveBalance.tenureYear}년차` : "—"}
                  />

                  <InfoItem
                    label="연차 기간"
                    value={
                      leaveBalance
                        ? `${formatDate(leaveBalance.periodStart)} ~ ${formatDate(leaveBalance.periodEnd)}`
                        : "—"
                    }
                  />

                  <InfoItem
                    label="부여"
                    value={leaveBalance ? `${leaveBalance.grantedDays}일` : "—"}
                  />

                  <InfoItem
                    label="사용"
                    value={leaveBalance ? `${leaveBalance.usedDays}일` : "—"}
                  />

                  <InfoItem
                    label="잔여"
                    value={leaveBalance ? `${leaveBalance.remainingDays}일` : "—"}
                  />
                </div>
              </Section>

              <Section title="조직 및 직무 정보">
                <div
                  style={{
                    display: "grid",
                    gridTemplateColumns:
                      "repeat(auto-fit, minmax(190px, 1fr))",
                    gap: 10,
                  }}
                >
                  <InfoItem
                    label="조직"
                    value={employeeData.organization?.orgName}
                  />

                  <InfoItem
                    label="직급"
                    value={employeeData.position?.positionName}
                  />

                  <InfoItem
                    label="직무"
                    value={employeeData.job?.jobName}
                  />
                </div>
              </Section>

              <Section title="회사 로그인 계정">
                {account ? (
                  <div
                    style={{
                      display: "grid",
                      gridTemplateColumns:
                        "repeat(auto-fit, minmax(190px, 1fr))",
                      gap: 10,
                    }}
                  >
                    <InfoItem
                      label="계정 ID"
                      value={account.accountId}
                    />

                    <InfoItem
                      label="회사 이메일"
                      value={account.email}
                    />

                    <InfoItem
                      label="계정 유형"
                      value={account.accountType}
                    />

                    <InfoItem
                      label="권한"
                      value={ROLE_LABELS[account.role] || account.role}
                    />

                    <InfoItem
                      label="계정 상태"
                      value={account.status}
                    />

                    <InfoItem
                      label="마지막 로그인"
                      value={formatDateTime(account.lastLoginAt)}
                    />

                    <InfoItem
                      label="계정 생성일"
                      value={formatDateTime(account.createdAt)}
                    />
                  </div>
                ) : (
                  <p className="data-table-page__loading">
                    연결된 회사 로그인 계정이 없습니다.
                  </p>
                )}
              </Section>
            </>
          )}

          {/* 인사 이력 */}
          {activeTab === "employment" && (
            <Section title="인사 발령 및 재직 이력">
              <RecordTable
                rows={employeeData.employmentHistory}
                columns={[
                  { key: "historyId", label: "인사 이력 ID" },
                  {
                    key: "eventDate",
                    label: "발령일",
                    render: formatDate,
                  },
                  { key: "eventType", label: "구분" },
                  {
                    key: "fromOrgId",
                    label: "이전 조직",
                    render: (value, row) =>
                      display(row.fromOrgName || value),
                  },
                  {
                    key: "toOrgId",
                    label: "변경 조직",
                    render: (value, row) =>
                      display(row.toOrgName || value),
                  },
                  {
                    key: "fromPositionId",
                    label: "이전 직급",
                    render: (value, row) =>
                      display(row.fromPositionName || value),
                  },
                  {
                    key: "toPositionId",
                    label: "변경 직급",
                    render: (value, row) =>
                      display(row.toPositionName || value),
                  },
                  {
                    key: "fromJobId",
                    label: "이전 직무",
                    render: (value, row) =>
                      display(row.fromJobName || value),
                  },
                  {
                    key: "toJobId",
                    label: "변경 직무",
                    render: (value, row) =>
                      display(row.toJobName || value),
                  },
                  {
                    key: "terminationReasonCode",
                    label: "퇴직 사유",
                    render: (value, row) =>
                      display(row.terminationReasonName || value),
                  },
                ]}
              />
            </Section>
          )}

          {/* 정보 변경 이력 */}
          {activeTab === "employment" && (
            <Section title="정보 변경 이력">
              <RecordTable
                rows={employeeData.profileHistory}
                columns={[
                  { key: "historyId", label: "변경 이력 ID" },
                  {
                    key: "createdAt",
                    label: "변경 일시",
                    render: formatDateTime,
                  },
                  {
                    key: "fieldName",
                    label: "변경 항목",
                    render: (value) =>
                      display(PROFILE_FIELD_LABELS[value] || value),
                  },
                  {
                    key: "oldValue",
                    label: "변경 전",
                    render: (value, row) =>
                      formatProfileValue(row.fieldName, value),
                  },
                  {
                    key: "newValue",
                    label: "변경 후",
                    render: (value, row) =>
                      formatProfileValue(row.fieldName, value),
                  },
                  {
                    key: "changedBy",
                    label: "변경자",
                    render: (value, row) =>
                      display(row.changedByName || value),
                  },
                ]}
              />
            </Section>
          )}

          {/* 근태 */}
          {activeTab === "attendance" && (
            <Section title="근태 기록">
              <RecordTable
                rows={employeeData.attendance}
                columns={[
                  { key: "attendanceId", label: "근태 ID" },
                  {
                    key: "workDate",
                    label: "근무일",
                    render: formatDate,
                  },
                  {
                    key: "checkInStandard",
                    label: "출근 기준",
                    render: (value) =>
                      value ? String(value).slice(0, 5) : "—",
                  },
                  {
                    key: "checkIn",
                    label: "출근 시간",
                    render: formatDateTime,
                  },
                  {
                    key: "checkOut",
                    label: "퇴근 시간",
                    render: formatDateTime,
                  },
                  { key: "status", label: "근태 상태" },
                ]}
              />
            </Section>
          )}

          {/* 휴가 */}
          {activeTab === "leaves" && (
            <Section title="휴가 기록">
              <RecordTable
                rows={employeeData.leaves}
                columns={[
                  { key: "leaveId", label: "휴가 ID" },
                  { key: "leaveType", label: "휴가 유형" },
                  {
                    key: "startDate",
                    label: "시작일",
                    render: formatDate,
                  },
                  {
                    key: "endDate",
                    label: "종료일",
                    render: formatDate,
                  },
                  { key: "days", label: "사용 일수" },
                  {
                    key: "createdAt",
                    label: "작성일",
                    render: formatDate,
                  },
                ]}
              />
            </Section>
          )}

          {/* 초과근무 */}
          {activeTab === "overtime" && (
            <Section title="초과근무 기록">
              <RecordTable
                rows={employeeData.overtime}
                columns={[
                  { key: "overtimeId", label: "초과근무 ID" },
                  {
                    key: "workDate",
                    label: "근무일",
                    render: formatDate,
                  },
                  { key: "hours", label: "초과근무 시간" },
                ]}
              />
            </Section>
          )}

          {/* 교육 */}
          {activeTab === "training" && (
            <Section title="교육 이력">
              <RecordTable
                rows={employeeData.training}
                columns={[
                  { key: "trainingId", label: "교육 이력 ID" },
                  { key: "trainingName", label: "교육명" },
                  {
                    key: "trainingDate",
                    label: "교육일",
                    render: formatDate,
                  },
                  { key: "hours", label: "교육 시간" },
                ]}
              />
            </Section>
          )}

          {/* 복지 */}
          {activeTab === "benefits" && (
            <Section title="복지 사용 내역">
              <RecordTable
                rows={employeeData.benefits ?? []}
                columns={[
                  { key: "benefitId", label: "복지 ID" },
                  { key: "benefitType", label: "복지 유형" },
                  {
                    key: "amount",
                    label: "금액",
                    render: (value) =>
                      value == null ? "—" : `${Number(value).toLocaleString("ko-KR")}원`,
                  },
                  {
                    key: "usedDate",
                    label: "사용일",
                    render: formatDate,
                  },
                ]}
              />
            </Section>
          )}

          {/* 상여 */}
          {activeTab === "bonuses" && (
            <Section title="상여 지급 내역">
              <RecordTable
                rows={employeeData.bonuses ?? []}
                columns={[
                  { key: "bonusId", label: "상여 ID" },
                  { key: "bonusType", label: "상여 유형" },
                  {
                    key: "amount",
                    label: "금액",
                    render: (value) =>
                      value == null ? "—" : `${Number(value).toLocaleString("ko-KR")}원`,
                  },
                  {
                    key: "paidDate",
                    label: "지급일",
                    render: formatDate,
                  },
                ]}
              />
            </Section>
          )}

          {/* 성과 평가 */}
          {activeTab === "evaluations" && (
            <Section title="성과 평가 이력">
              <RecordTable
                rows={employeeData.evaluations ?? []}
                columns={[
                  { key: "evalId", label: "평가 ID" },
                  {
                    key: "evalYear",
                    label: "평가 연도",
                    render: (value) => (value == null ? "—" : `${value}년`),
                  },
                  { key: "evalGrade", label: "등급" },
                  {
                    key: "evaluatorEmployeeId",
                    label: "평가자",
                    render: (value, row) => row.evaluatorEmployeeName || value || "—",
                  },
                ]}
              />
            </Section>
          )}

          {/* 채용 */}
          {activeTab === "recruitment" && (
            <Section title="채용 이력">
              <RecordTable
                rows={employeeData.recruitment}
                columns={[
                  { key: "recruitmentId", label: "채용 이력 ID" },
                  {
                    key: "recruitChannelId",
                    label: "채용 채널",
                    render: (value, row) =>
                      display(row.recruitChannelName || value),
                  },
                  {
                    key: "applyDate",
                    label: "지원일",
                    render: formatDate,
                  },
                  {
                    key: "hireDate",
                    label: "입사일",
                    render: formatDate,
                  },
                ]}
              />
            </Section>
          )}

          {/* 매장 근무 일정 */}
          {activeTab === "schedules" && (
            <Section title="매장 근무 일정">
              <RecordTable
                rows={employeeData.storeSchedules}
                columns={[
                  { key: "scheduleId", label: "매장 근무 일정 ID" },
                  {
                    key: "workDate",
                    label: "근무일",
                    render: formatDate,
                  },
                  { key: "storeId", label: "매장", render: (value, row) => display(row.storeName || value) },
                  { key: "shift", label: "근무조" },
                ]}
              />
            </Section>
          )}
        </>
      ) : (
        <p className="data-table-page__loading">
          직원 정보를 찾을 수 없습니다.
        </p>
      )}
    </div>
  );
}
