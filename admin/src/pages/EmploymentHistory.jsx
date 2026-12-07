import { usePagedList } from "../hooks/usePagedList";
import TableApiInfo from "../components/TableApiInfo";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";

const EVENT_LABELS = {
  JOIN: "입사",
  HIRE: "입사",
  PROMOTION: "승진",
  TRANSFER: "이동",
  TERMINATION: "퇴직",
  RESIGNATION: "퇴직",
  입사: "입사",
  승진: "승진",
  이동: "이동",
  직무변경: "직무변경",
  퇴직: "퇴직",
};

function formatDate(value) {
  if (!value) return "—";

  const date = String(value).slice(0, 10);
  const parts = date.split("-");

  if (parts.length !== 3) return value;

  return `${parts[0]}. ${parts[1]}. ${parts[2]}.`;
}

function eventLabel(value) {
  return EVENT_LABELS[value] || value || "—";
}

function InfoBadge({ value }) {
  const label = eventLabel(value);

  const colors = {
    입사: { background: "#EAF0EA", color: "var(--spruce)" },
    승진: { background: "#E8EDF5", color: "#405B83" },
    이동: { background: "#F4EFE3", color: "#8A6A32" },
    직무변경: { background: "#EDEAF5", color: "#5B4B83" },
    퇴직: { background: "#FBEDEC", color: "var(--rust)" },
  };

  const style = colors[label] || {
    background: "var(--bg)",
    color: "var(--stone)",
  };

  return (
    <span
      style={{
        display: "inline-block",
        padding: "4px 9px",
        borderRadius: "var(--radius)",
        fontSize: 11,
        fontWeight: 600,
        background: style.background,
        color: style.color,
      }}
    >
      {label}
    </span>
  );
}

export default function EmploymentHistory() {
  const list = usePagedList("hist-employment");
  const { rows, loading, connected } = list;
  const error = list.error;

  return (
    <div className="data-table-page">

      {/* 페이지 제목 */}
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            인사(HR)
          </p>

          <h2>전체 인사 이력</h2>

          <TableApiInfo table="hist_employment" api="/api/hist-employment" />
        </div>

        <button
          className="btn btn--outline btn--small"
          onClick={() => list.reload()}
          disabled={loading}
        >
          {loading ? "불러오는 중…" : "새로고침"}
        </button>
      </div>

      {/* 연결 상태 */}
      {connected === false && (
        <div
          className="connection-banner is-off"
          style={{ marginBottom: 16 }}
        >
          백엔드 미연결 — 인사 이력을 불러올 수 없습니다.
        </div>
      )}

      <ListToolbar {...list.toolbarProps} placeholder="직원 이름·사번·변동 구분 검색" />

      {/* 테이블 */}
      {loading ? (
        <p className="data-table-page__loading">
          인사 이력을 불러오는 중…
        </p>
      ) : error ? (
        <div
          className="connection-banner is-off"
          style={{ marginBottom: 16 }}
        >
          {error}
        </div>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">
          {list.filtered ? "검색 결과가 없습니다." : "등록된 인사 이력이 없습니다."}
        </p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <SortTh columnKey="historyId" {...list.sortProps}>인사 이력 ID</SortTh>
                  <SortTh columnKey="eventDate" {...list.sortProps}>발령일</SortTh>
                  <SortTh columnKey="employeeId" {...list.sortProps}>직원 이름</SortTh>
                  <SortTh columnKey="employeeId" {...list.sortProps}>사번</SortTh>
                  <SortTh columnKey="eventType" {...list.sortProps}>변동 구분</SortTh>
                  <SortTh columnKey="fromOrgId" {...list.sortProps}>이전 조직</SortTh>
                  <SortTh columnKey="toOrgId" {...list.sortProps}>변경 조직</SortTh>
                  <SortTh columnKey="fromPositionId" {...list.sortProps}>이전 직급</SortTh>
                  <SortTh columnKey="toPositionId" {...list.sortProps}>변경 직급</SortTh>
                  <SortTh columnKey="fromJobId" {...list.sortProps}>이전 직무</SortTh>
                  <SortTh columnKey="toJobId" {...list.sortProps}>변경 직무</SortTh>
                  <SortTh columnKey="terminationReasonCode" {...list.sortProps}>퇴직 사유</SortTh>
                </tr>
              </thead>

              <tbody>
                {rows.map((row, index) => (
                  <tr key={row.historyId || index}>
                    <td>{row.historyId ?? "—"}</td>
                    <td>
                      {formatDate(row.eventDate)}
                    </td>

                    <td
                      style={{
                        fontFamily: "inherit",
                        fontWeight: 600,
                      }}
                    >
                      {row.employeeName || "—"}
                    </td>

                    <td
                      style={{
                        fontSize: 11,
                        color: "var(--stone)",
                      }}
                    >
                      {row.employeeId || "—"}
                    </td>

                    <td>
                      <InfoBadge value={row.eventType} />
                    </td>

                    <td>
                      {row.fromOrgName || "—"}
                    </td>

                    <td>
                      {row.toOrgName || "—"}
                    </td>

                    <td>
                      {row.fromPositionName || "—"}
                    </td>

                    <td>
                      {row.toPositionName || "—"}
                    </td>

                    <td>
                      {row.fromJobName || "—"}
                    </td>

                    <td>
                      {row.toJobName || "—"}
                    </td>

                    <td>
                      {row.terminationReasonCode || "—"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* 페이지 이동 */}
          <ListPager {...list.pagerProps} />
        </>
      )}

      <p
        style={{
          marginTop: 12,
          fontSize: 11,
          color: "var(--stone)",
        }}
      >
        인사 이력은 직원 등록, 승진, 부서 이동, 직무 변경 및 퇴직 등
        인사 변동에 따라 기록되는 데이터입니다.
      </p>

    </div>
  );
}
