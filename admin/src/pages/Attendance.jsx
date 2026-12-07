import { kstNow, kstToday } from "../utils/kstDate";
import HeadActions from "../components/HeadActions";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import PlainSelect from "../components/PlainSelect";
import { ATTENDANCE_STATUS_OPTIONS } from "../config/fieldOptions";
import EmployeeSelect from "../components/EmployeeSelect";
import { useAdminAuth } from "../context/AdminAuthContext";

function formatDate(value) {
  if (!value) return "\u2014";
  const d = String(value).slice(0, 10).split("-");
  if (d.length !== 3) return value;
  return `${d[0]}. ${d[1]}. ${d[2]}.`;
}

function formatDateTime(value) {
  if (!value) return "\u2014";
  const s = String(value);
  const date = s.slice(0, 10).split("-");
  const time = s.slice(11, 16);
  if (date.length !== 3 || !time) return value;
  return `${date[0]}. ${date[1]}. ${date[2]}. ${time}`;
}

function toDateTimeLocal(value) {
  return value ? String(value).slice(0, 16) : "";
}

function toDateTimePayload(value) {
  if (!value) return null;
  return value.length === 16 ? `${value}:00` : value;
}

function StatusBadge({ value }) {
  const colors = {
    "\uc815\uc0c1": { background: "#EAF0EA", color: "var(--spruce)" },
    "\uc9c0\uac01": { background: "#F4EFE3", color: "#8A6A32" },
    "\uacb0\uadfc": { background: "#FBEDEC", color: "var(--rust)" },
    "\ucd9c\uadfc\uc911": { background: "#E8EDF5", color: "#405B83" },
  };
  const style = colors[value] || { background: "var(--bg)", color: "var(--stone)" };
  return (
    <span
      style={{
        display: "inline-block",
        padding: "4px 9px",
        borderRadius: "var(--radius)",
        fontSize: 11,
        fontWeight: 600,
        ...style,
      }}
    >
      {value || "\u2014"}
    </span>
  );
}

function useLiveClock() {
  const [now, setNow] = useState(new Date());
  useEffect(() => {
    const id = setInterval(() => setNow(new Date()), 1000);
    return () => clearInterval(id);
  }, []);
  const kst = kstNow(now);
  const hh = kst.slice(11, 13);
  const mm = kst.slice(14, 16);
  const ss = kst.slice(17, 19);
  const days = ["\uc77c", "\uc6d4", "\ud654", "\uc218", "\ubaa9", "\uae08", "\ud1a0"];
  const dateStr = `${kst.slice(0, 4)}. ${kst.slice(5, 7)}. ${kst.slice(8, 10)}. (${days[new Date(`${kst.slice(0, 10)}T00:00:00`).getDay()]})`;
  return { time: `${hh}:${mm}:${ss}`, date: dateStr };
}

export default function Attendance() {
  const { admin } = useAdminAuth();
  const clock = useLiveClock();

  const [todayRecord, setTodayRecord] = useState(null);
  const [stampLoading, setStampLoading] = useState(false);
  const [stampError, setStampError] = useState("");

  const [myEmployee, setMyEmployee] = useState(null);
  const [myOnly, setMyOnly] = useState(false);
  const [editing, setEditing] = useState(null);
  const [creating, setCreating] = useState(false);
  const [attendanceForm, setAttendanceForm] = useState({ workDate: "", checkIn: "", checkOut: "", status: "정상" });
  const [editSubmitting, setEditSubmitting] = useState(false);
  const [editError, setEditError] = useState("");

  const today = kstToday();

  // 내 출근 기준 시간(직원 정보의 checkInStandard). 지정하지 않았으면 서버 기본값 09:00.
  const myCheckInStandard = (() => {
    if (!myEmployee) return null;
    return myEmployee.checkInStandard ? String(myEmployee.checkInStandard).slice(0, 5) : "09:00";
  })();

  useEffect(() => {
    loadMyEmployee();
  }, []);

  const adminEmployeeId = admin?.employeeId ?? null;

  // 서버에서 한 페이지만 가져온다(검색·기간·정렬·페이지 크기 포함). '내 기록만'이면 내 직원 ID로 거른다.
  const list = usePagedList("fact-attendance", { extraParams: { employeeId: myOnly && adminEmployeeId ? adminEmployeeId : "" } });
  const { rows, loading: listLoading, page } = list;

  useEffect(() => {
    if (adminEmployeeId) loadTodayRecord(adminEmployeeId);
  }, [adminEmployeeId]);

  // 내 직원 정보 한 건만 조회한다(출근 기준 시간 표시용).
  async function loadMyEmployee() {
    if (!admin?.employeeId) return;
    try {
      const res = await apiFetch(`/dim-employee/${encodeURIComponent(admin.employeeId)}`);
      if (res.ok) setMyEmployee(await res.json());
    } catch {
      // 조회 실패 시 기준 시간을 표시하지 않는다
    }
  }

  async function loadTodayRecord(empId) {
    try {
      const res = await apiFetch(
        `/fact-attendance?employeeId=${empId}&size=1&sort=workDate,desc`
      );
      if (!res.ok) return;
      const data = await res.json();
      const record = (data.content ?? []).find(
        (r) => String(r.workDate).slice(0, 10) === today
      );
      setTodayRecord(record ?? null);
    } catch {
      setTodayRecord(null);
    }
  }

  async function handleCheckIn() {
    if (!admin?.employeeId) return;
    setStampLoading(true);
    setStampError("");
    try {
      const res = await apiFetch("/fact-attendance/check-in", {
        method: "POST",
        body: JSON.stringify({ employeeId: admin.employeeId }),
      });
      const data = await res.json();
      if (!res.ok) { setStampError(data.message || "\ucd9c\uadfc \ucc98\ub9ac \uc2e4\ud328"); return; }
      setTodayRecord(data);
      list.reloadFirst();
    } catch {
      setStampError("\ucd9c\uadfc \ucc98\ub9ac \uc911 \uc624\ub958\uac00 \ubc1c\uc0dd\ud588\uc2b5\ub2c8\ub2e4.");
    } finally {
      setStampLoading(false);
    }
  }

  async function handleCheckOut() {
    if (!admin?.employeeId) return;
    setStampLoading(true);
    setStampError("");
    try {
      const res = await apiFetch("/fact-attendance/check-out", {
        method: "POST",
        body: JSON.stringify({ employeeId: admin.employeeId }),
      });
      const data = await res.json();
      if (!res.ok) { setStampError(data.message || "\ud1f4\uadfc \ucc98\ub9ac \uc2e4\ud328"); return; }
      setTodayRecord(data);
      list.reloadFirst();
    } catch {
      setStampError("\ud1f4\uadfc \ucc98\ub9ac \uc911 \uc624\ub958\uac00 \ubc1c\uc0dd\ud588\uc2b5\ub2c8\ub2e4.");
    } finally {
      setStampLoading(false);
    }
  }

  function openCreateAttendance() {
    setEditing(null);
    setCreating(true);
    setAttendanceForm({
      employeeId: "",
      workDate: today,
      checkIn: "",
      checkOut: "",
      status: "정상",
    });
    setEditError("");
  }

  function openEditAttendance(row) {
    setCreating(false);
    setEditing(row);
    setAttendanceForm({
      employeeId: row.employeeId || "",
      workDate: row.workDate ? String(row.workDate).slice(0, 10) : "",
      checkIn: toDateTimeLocal(row.checkIn),
      checkOut: toDateTimeLocal(row.checkOut),
      status: row.status || "정상",
    });
    setEditError("");
  }

  async function handleSaveAttendance(e) {
    e.preventDefault();
    const isEdit = !!editing;
    const employeeId = isEdit ? editing.employeeId : attendanceForm.employeeId;
    if (!employeeId) {
      setEditError("직원을 선택해야 합니다.");
      return;
    }

    setEditSubmitting(true);
    setEditError("");
    try {
      const payload = {
        employeeId,
        workDate: attendanceForm.workDate,
        checkIn: toDateTimePayload(attendanceForm.checkIn),
        checkOut: toDateTimePayload(attendanceForm.checkOut),
        status: attendanceForm.status,
      };
      const url = isEdit
        ? `/fact-attendance/${editing.attendanceId}`
        : "/fact-attendance";
      const res = await apiFetch(url, {
        method: isEdit ? "PUT" : "POST",
        body: JSON.stringify(payload),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) {
        setEditError(data.message || (isEdit ? "근태 수정에 실패했습니다." : "근태 등록에 실패했습니다."));
        return;
      }
      setEditing(null);
      setCreating(false);
      await list.reload();
      if (adminEmployeeId === employeeId) await loadTodayRecord(employeeId);
    } catch (error) {
      setEditError(error.message || "근태 저장 중 오류가 발생했습니다.");
    } finally {
      setEditSubmitting(false);
    }
  }

  async function handleDeleteAttendance(row) {
    if (!window.confirm(`${row.employeeName || row.employeeId} 직원의 ${formatDate(row.workDate)} 근태 기록을 삭제하시겠습니까?`)) return;
    const res = await apiFetch(`/fact-attendance/${row.attendanceId}`, { method: "DELETE" });
    if (res.ok || res.status === 204) {
      await list.reload();
      if (adminEmployeeId === row.employeeId) await loadTodayRecord(row.employeeId);
    } else {
      const data = await res.json().catch(() => ({}));
      alert(data.message || "근태 삭제에 실패했습니다.");
    }
  }

  const hasCheckIn = !!todayRecord?.checkIn;
  const hasCheckOut = !!todayRecord?.checkOut;

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">{"\uc778\uc0ac(HR)"}</p>
          <h2>{"\uadfc\ud0dc"}</h2>
          <TableApiInfo table="fact_attendance" api="/api/fact-attendance" />
        </div>
      </div>

      {admin?.employeeId && (
        <div
          style={{
            background: "var(--panel)",
            border: "1px solid var(--line)",
            borderRadius: "var(--radius)",
            padding: "16px 24px",
            marginBottom: 24,
          }}
        >
          {/* 메인 행 */}
          <div style={{ display: "flex", alignItems: "center", gap: 28 }}>
            {/* 현재 시각 */}
            <div>
              <p style={{ fontSize: 11, color: "var(--stone)", marginBottom: 2 }}>{clock.date}</p>
              <p style={{ fontSize: 22, fontWeight: 700, letterSpacing: 1, color: "var(--ink)", fontVariantNumeric: "tabular-nums", lineHeight: 1 }}>
                {clock.time}
              </p>
              {admin.name && (
                <p style={{ fontSize: 12, color: "var(--stone)", marginTop: 4 }}>{admin.name}</p>
              )}
            </div>

            <div style={{ width: 1, height: 44, background: "var(--line)", flexShrink: 0 }} />

            {/* 출근 / 퇴근 기록 */}
            <div style={{ display: "flex", gap: 24 }}>
              <div>
                <p style={{ fontSize: 11, color: "var(--stone)", marginBottom: 3 }}>{"\ucd9c\uadfc"}</p>
                <p style={{ fontSize: 15, fontWeight: 700, color: hasCheckIn ? "var(--ink)" : "var(--line)", fontVariantNumeric: "tabular-nums" }}>
                  {hasCheckIn ? String(todayRecord.checkIn).slice(11, 16) : "--:--"}
                </p>
                {myCheckInStandard && (
                  <p style={{ fontSize: 11, color: "var(--stone)", marginTop: 3 }}>
                    {`기준 ${myCheckInStandard}`}
                  </p>
                )}
              </div>
              <div>
                <p style={{ fontSize: 11, color: "var(--stone)", marginBottom: 3 }}>{"\ud1f4\uadfc"}</p>
                <p style={{ fontSize: 15, fontWeight: 700, color: hasCheckOut ? "var(--ink)" : "var(--line)", fontVariantNumeric: "tabular-nums" }}>
                  {hasCheckOut ? String(todayRecord.checkOut).slice(11, 16) : "--:--"}
                </p>
              </div>
              {hasCheckIn && (
                <div style={{ display: "flex", alignItems: "center" }}>
                  <StatusBadge value={todayRecord.status} />
                </div>
              )}
            </div>

            {/* 버튼 */}
            <div style={{ marginLeft: "auto", display: "flex", gap: 8 }}>
              <button
                className="btn btn--primary"
                onClick={handleCheckIn}
                disabled={stampLoading || hasCheckIn}
                style={{ fontSize: 13, padding: "8px 20px" }}
              >
                {"\ucd9c\uadfc"}
              </button>
              <button
                className="btn btn--outline"
                onClick={handleCheckOut}
                disabled={stampLoading || !hasCheckIn || hasCheckOut}
                style={{ fontSize: 13, padding: "8px 20px" }}
              >
                {"\ud1f4\uadfc"}
              </button>
            </div>
          </div>

          {/* 에러 메시지 — 항상 아래에 */}
          {stampError && (
            <p style={{ color: "var(--rust)", fontSize: 12, marginTop: 12 }}>
              {stampError}
            </p>
          )}
        </div>
      )}

      <HeadActions><button className="btn btn--primary btn--small" onClick={openCreateAttendance}>+ 등록</button></HeadActions>

      {/* 목록 헤더 */}
      <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 12 }}>
        <p style={{ fontSize: 13, fontWeight: 600, color: "var(--ink)" }}>
          {myOnly ? "\ub0b4 \uadfc\ud0dc \uc774\ub825" : "\uc804\uccb4 \uadfc\ud0dc \uc774\ub825"}
        </p>
        <div style={{ display: "flex", gap: 8 }}>
          {adminEmployeeId && (
            <button
              className={myOnly ? "btn btn--primary" : "btn btn--outline"}
              onClick={() => setMyOnly((v) => !v)}
              style={{ fontSize: 12, padding: "5px 14px" }}
            >
              {myOnly ? "\uc804\uccb4 \ubcf4\uae30" : "\ub0b4 \uae30\ub85d\ub9cc"}
            </button>
          )}
        </div>
      </div>

      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (직원 ID·상태 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {listLoading ? (
        <p className="data-table-page__loading">{"\ubd88\ub7ec\uc624\ub294 \uc911\u2026"}</p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "\ub370\uc774\ud130\uac00 \uc5c6\uc2b5\ub2c8\ub2e4."}</p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <SortTh columnKey="attendanceId" {...list.sortProps}>근태 ID</SortTh>
                  <SortTh columnKey="employeeId" {...list.sortProps}>{"\uc9c1\uc6d0"}</SortTh>
                  <SortTh columnKey="workDate" {...list.sortProps}>{"\uadfc\ubb34\uc77c"}</SortTh>
                  <th>출근 기준</th>
                  <SortTh columnKey="checkIn" {...list.sortProps}>{"\ucd9c\uadfc \uc2dc\uac04"}</SortTh>
                  <SortTh columnKey="checkOut" {...list.sortProps}>{"\ud1f4\uadfc \uc2dc\uac04"}</SortTh>
                  <SortTh columnKey="status" {...list.sortProps}>{"\uc0c1\ud0dc"}</SortTh>
                  <th style={{ width: 130 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.attendanceId}>
                    <td>{row.attendanceId}</td>
                    <td>{row.employeeName || row.employeeId || "\u2014"}</td>
                    <td>{formatDate(row.workDate)}</td>
                    <td>{row.checkInStandard ? String(row.checkInStandard).slice(0, 5) : "\u2014"}</td>
                    <td>{formatDateTime(row.checkIn)}</td>
                    <td>{formatDateTime(row.checkOut)}</td>
                    <td><StatusBadge value={row.status} /></td>
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button className="btn btn--outline btn--small" style={{ fontSize: 11 }} onClick={() => openEditAttendance(row)}>수정</button>
                        <button className="btn btn--small" style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDeleteAttendance(row)}>삭제</button>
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

      {(editing || creating) && (
        <div className="modal-overlay" onClick={() => { setEditing(null); setCreating(false); }}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 520 }}>
            <div className="modal__header">
              <h2>근태 {editing ? "수정" : "등록"}</h2>
              <button className="modal__close" onClick={() => { setEditing(null); setCreating(false); }}>✕</button>
            </div>
            <form className="modal__body admin-form" onSubmit={handleSaveAttendance}>
              {editing && (
                <label className="admin-form__field">
                  <span>근태 ID (읽기 전용)</span>
                  <input value={editing.attendanceId ?? ""} readOnly disabled />
                </label>
              )}
              {editing ? (
                <label className="admin-form__field">
                  <span>직원</span>
                  <input value={editing.employeeName || editing.employeeId || ""} readOnly disabled />
                </label>
              ) : (
                <label className="admin-form__field">
                  <span>직원 *</span>
                  <EmployeeSelect
                    value={attendanceForm.employeeId ?? ""}
                    onChange={(next) => setAttendanceForm((prev) => ({ ...prev, employeeId: next }))}
                    required
                  />
                </label>
              )}
              <label className="admin-form__field">
                <span>근무일 *</span>
                <input type="date" value={attendanceForm.workDate} onChange={(e) => setAttendanceForm((prev) => ({ ...prev, workDate: e.target.value }))} required />
              </label>
              <label className="admin-form__field">
                <span>출근 시간</span>
                <input type="datetime-local" value={attendanceForm.checkIn} onChange={(e) => setAttendanceForm((prev) => ({ ...prev, checkIn: e.target.value }))} />
              </label>
              <label className="admin-form__field">
                <span>퇴근 시간</span>
                <input type="datetime-local" value={attendanceForm.checkOut} onChange={(e) => setAttendanceForm((prev) => ({ ...prev, checkOut: e.target.value }))} />
              </label>
              <label className="admin-form__field">
                <span>출근 기준 시간</span>
                <input value={editing?.checkInStandard ? String(editing.checkInStandard).slice(0, 5) : ""} readOnly placeholder="저장 시 직원 출근 기준 시간으로 자동 기록" style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }} />
              </label>
              <label className="admin-form__field">
                <span>상태 *</span>
                <PlainSelect
                  value={attendanceForm.status ?? ""}
                  options={ATTENDANCE_STATUS_OPTIONS}
                  onChange={(next) => setAttendanceForm((prev) => ({ ...prev, status: next }))}
                  required
                />
              </label>
              {editError && <p style={{ color: "var(--rust)", fontSize: 13 }}>{editError}</p>}
              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => { setEditing(null); setCreating(false); }}>취소</button>
                <button type="submit" className="btn btn--primary" disabled={editSubmitting}>{editSubmitting ? (editing ? "수정 중…" : "등록 중…") : (editing ? "수정" : "등록")}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
