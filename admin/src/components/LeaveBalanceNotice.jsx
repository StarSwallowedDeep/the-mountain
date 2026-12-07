import { useLeaveBalance } from "../hooks/useLeaveBalance";

function formatDays(value) {
  return Number(value).toLocaleString("ko-KR", { maximumFractionDigits: 1 });
}

// 휴가 등록 폼에서 선택한 직원의 연차 잔여 현황을 보여준다.
// requestedDays를 넘기면 잔여 초과 여부를 색으로 표시한다.
export default function LeaveBalanceNotice({ employeeId, asOf, requestedDays }) {
  const { balance, loading, error } = useLeaveBalance(employeeId, asOf || undefined);

  if (!employeeId) return null;
  if (loading) return <small style={{ color: "var(--stone)" }}>연차 현황을 불러오는 중입니다.</small>;
  if (error) return <small style={{ color: "var(--rust)" }}>{error}</small>;
  if (!balance) return null;

  const exceeded = requestedDays !== "" && requestedDays != null
    && Number(requestedDays) > Number(balance.remainingDays);

  return (
    <small style={{ color: exceeded ? "var(--rust)" : "var(--stone)" }}>
      {balance.tenureYear}년차 · 부여 {formatDays(balance.grantedDays)}일 · 사용 {formatDays(balance.usedDays)}일
      · 잔여 <strong>{formatDays(balance.remainingDays)}일</strong>
      {" "}({balance.periodStart} ~ {balance.periodEnd})
      {exceeded && " · 잔여 연차를 초과합니다."}
    </small>
  );
}