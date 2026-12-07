import { kstToday } from "../utils/kstDate";
import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import { useAdminAuth } from "../context/AdminAuthContext";
import PlainSelect from "../components/PlainSelect";

const TYPE_COLORS = {
  "회의":  "#1976d2",
  "출장":  "#e65100",
  "휴가":  "#2e7d32",
  "기타":  "#6d4c41",
};

const TYPES = ["회의", "출장", "휴가", "기타"];
const WEEKDAYS = ["일", "월", "화", "수", "목", "금", "토"];
const MAX_LANES = 3;
const LANE_HEIGHT = 20;

// 시간은 선택 입력이라 있을 때만 붙인다(서버 응답은 HH:mm:ss).
function dateWithDay(d) {
  if (!d) return "";
  const [y, m, day] = String(d).slice(0, 10).split("-").map(Number);
  return `${d}(${WEEKDAYS[new Date(y, m - 1, day).getDay()]})`;
}

function periodText(s) {
  const st = s.startTime ? String(s.startTime).slice(0, 5) : "";
  const et = s.endTime ? String(s.endTime).slice(0, 5) : "";
  const sd = dateWithDay(s.startDate);
  const ed = dateWithDay(s.endDate);
  if (!st) return s.startDate === s.endDate ? sd : `${sd} ~ ${ed}`;
  if (s.startDate === s.endDate) return `${sd} ${st}${et ? ` ~ ${et}` : ""}`;
  return `${sd} ${st} ~ ${ed}${et ? ` ${et}` : ""}`;
}

// 달력 막대 앞 시간: 하루 일정은 시작~종료, 여러 날은 첫 구간에 시작, 마지막 구간에 종료만
function barTime(s, continuesLeft, continuesRight) {
  const st = s.startTime ? String(s.startTime).slice(0, 5) : "";
  const et = s.endTime ? String(s.endTime).slice(0, 5) : "";
  if (s.startDate === s.endDate) return st ? `${st}${et ? `~${et}` : ""} ` : "";
  const head = !continuesLeft && st ? `${st}~` : "";
  const tail = !continuesRight && et ? `~${et}` : "";
  return head || tail ? `${head}${tail} ` : "";
}

// 직원별 막대 색: 배경이 밝은 색은 어두운 글자, 어두운 색은 흰 글자
const EMPLOYEE_PALETTE = [
  { bg: "#1565c0", fg: "#fff" },
  { bg: "#c62828", fg: "#fff" },
  { bg: "#2e7d32", fg: "#fff" },
  { bg: "#6a1b9a", fg: "#fff" },
  { bg: "#bf360c", fg: "#fff" },
  { bg: "#00695c", fg: "#fff" },
  { bg: "#ad1457", fg: "#fff" },
  { bg: "#4e342e", fg: "#fff" },
  { bg: "#ffd54f", fg: "#222" },
  { bg: "#81d4fa", fg: "#222" },
  { bg: "#a5d6a7", fg: "#222" },
  { bg: "#ce93d8", fg: "#222" },
  { bg: "#ffab91", fg: "#222" },
  { bg: "#b0bec5", fg: "#222" },
];

function employeeColor(employeeId) {
  const key = String(employeeId ?? "");
  let h = 0;

  for (let i = 0; i < key.length; i++) {
    h = (h * 31 + key.charCodeAt(i)) >>> 0;
  }

  return EMPLOYEE_PALETTE[h % EMPLOYEE_PALETTE.length];
}

// 한 주(7칸, 달 밖은 null)의 막대 구간과 레인을 계산한다
function buildWeekRow(dates, schedules) {
  const valid = dates.filter(Boolean);
  const weekFirst = valid[0];
  const weekLast = valid[valid.length - 1];

  const segs = schedules
    .filter(s => s.startDate <= weekLast && s.endDate >= weekFirst)
    .map(s => {
      const segStart = s.startDate > weekFirst ? s.startDate : weekFirst;
      const segEnd = s.endDate < weekLast ? s.endDate : weekLast;

      return {
        s,
        colS: dates.indexOf(segStart),
        colE: dates.indexOf(segEnd),
        continuesLeft: s.startDate < segStart,
        continuesRight: s.endDate > segEnd,
        lane: 0,
      };
    })
    .sort((a, b) =>
      a.colS - b.colS ||
      (b.colE - b.colS) - (a.colE - a.colS) ||
      String(a.s.startTime || "").localeCompare(String(b.s.startTime || "")) ||
      String(a.s.scheduleId).localeCompare(String(b.s.scheduleId)));

  const laneEnds = [];

  segs.forEach(seg => {
    let lane = laneEnds.findIndex(end => end < seg.colS);
    if (lane === -1) lane = laneEnds.length;
    laneEnds[lane] = seg.colE;
    seg.lane = lane;
  });

  const hiddenByCol = [0, 0, 0, 0, 0, 0, 0];

  segs.filter(seg => seg.lane >= MAX_LANES).forEach(seg => {
    for (let c = seg.colS; c <= seg.colE; c++) hiddenByCol[c]++;
  });

  return {
    dates,
    segs: segs.filter(seg => seg.lane < MAX_LANES),
    laneCount: Math.min(laneEnds.length, MAX_LANES),
    hiddenByCol,
  };
}

function getDaysInMonth(year, month) {
  return new Date(year, month, 0).getDate();
}

function getFirstDayOfMonth(year, month) {
  return new Date(year, month - 1, 1).getDay();
}

export default function GroupwareSchedule() {
  const { admin } = useAdminAuth();
  const today = new Date(`${kstToday()}T00:00:00`); // 한국 날짜 기준
  const [year, setYear] = useState(today.getFullYear());
  const [month, setMonth] = useState(today.getMonth() + 1);
  const [schedules, setSchedules] = useState([]);
  const [modal, setModal] = useState(null); // { mode: "create"|"edit"|"detail", data? }
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [orgName, setOrgName] = useState("");

  // 일정은 본인 것만 등록·수정한다. 조직(읽기 전용) 표시용으로 로그인한 직원 한 명만 조회해 소속 조직 이름을 얻는다(서버가 저장 시 같은 값으로 채운다).
  const formEmployeeId = admin?.employeeId;
  useEffect(() => {
    if (!formEmployeeId) { setOrgName(""); return undefined; }
    let cancelled = false;
    apiFetch(`/dim-employee/${encodeURIComponent(formEmployeeId)}`)
      .then((res) => (res.ok ? res.json() : null))
      .then((emp) => { if (!cancelled) setOrgName(emp?.orgName ?? ""); })
      .catch(() => { if (!cancelled) setOrgName(""); });
    return () => { cancelled = true; };
  }, [formEmployeeId]);
  useEffect(() => { loadMonthly(); }, [year, month]);

  async function loadMonthly() {
    const res = await apiFetch(
      `/fact-schedule/monthly?year=${year}&month=${month}`
    );

    if (res.ok) {
      setSchedules(await res.json());
    }
  }

  function prevMonth() {
    if (month === 1) {
      setYear(y => y - 1);
      setMonth(12);
    } else {
      setMonth(m => m - 1);
    }
  }

  function nextMonth() {
    if (month === 12) {
      setYear(y => y + 1);
      setMonth(1);
    } else {
      setMonth(m => m + 1);
    }
  }

  function openCreate(dateStr) {
    setForm({
      title: "",
      scheduleType: "회의",
      startDate: dateStr,
      endDate: dateStr,
      startTime: "",
      endTime: "",
      description: "",
    });

    setError("");
    setModal({ mode: "create" });
  }

  function openEdit(s) {
    setForm({ ...s });
    setError("");
    setModal({ mode: "edit" });
  }

  function openDetail(s) {
    setModal({ mode: "detail", data: s });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      const payload = { ...form, startTime: form.startTime || null, endTime: form.endTime || null };
      // 직원·조직은 서버가 로그인한 직원 기준으로 채우므로 보내지 않는다.
      delete payload.employeeId;
      delete payload.orgId;
      // 일정 ID는 DB에서 자동 생성되며 수정 시에도 URL로만 전달합니다.
      delete payload.scheduleId;

      const res = modal.mode === "create"
        ? await apiFetch("/fact-schedule", {
            method: "POST",
            body: JSON.stringify(payload),
          })
        : await apiFetch(`/fact-schedule/${form.scheduleId}`, {
            method: "PUT",
            body: JSON.stringify(payload),
          });

      const d = await res.json().catch(() => ({}));

      if (!res.ok) {
        setError(d.message || "오류가 발생했습니다.");
        return;
      }

      setModal(null);
      await loadMonthly();
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("일정을 삭제하시겠습니까?")) return;

    const res = await apiFetch(
      `/fact-schedule/${id}`,
      { method: "DELETE" }
    );

    if (res.ok || res.status === 204) {
      setModal(null);
      await loadMonthly();
    } else {
      alert("삭제 실패");
    }
  }

  const daysInMonth = getDaysInMonth(year, month);
  const firstDay = getFirstDayOfMonth(year, month);
  const monthPrefix = `${year}-${String(month).padStart(2, "0")}`;
  const cells = [];

  for (let i = 0; i < firstDay; i++) cells.push(null);
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push(`${monthPrefix}-${String(d).padStart(2, "0")}`);
  }
  while (cells.length % 7 !== 0) cells.push(null);

  const weekRows = [];

  for (let i = 0; i < cells.length; i += 7) {
    weekRows.push(buildWeekRow(cells.slice(i, i + 7), schedules));
  }

  const daySchedules = modal?.mode === "day"
    ? schedules.filter(s => s.startDate <= modal.date && s.endDate >= modal.date)
    : [];

  const todayStr = kstToday();

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">그룹웨어</p>
          <h2>일정</h2>
          <TableApiInfo table="fact_schedule" api="/api/fact-schedule" />
        </div>

        <button
          className="btn btn--primary btn--small"
          onClick={() => openCreate(kstToday())}
        >
          + 등록
        </button>
      </div>

      {/* 월 네비게이션 */}
      <div style={{
        display: "flex",
        alignItems: "center",
        gap: 16,
        marginBottom: 16,
      }}>
        <button className="btn btn--outline btn--small" onClick={prevMonth}>
          ◀
        </button>

        <span style={{ fontSize: 18, fontWeight: 600 }}>
          {year}년 {month}월
        </span>

        <button className="btn btn--outline btn--small" onClick={nextMonth}>
          ▶
        </button>

        <button
          className="btn btn--outline btn--small"
          onClick={() => {
            setYear(today.getFullYear());
            setMonth(today.getMonth() + 1);
          }}
        >
          오늘
        </button>
      </div>

      {/* 달력 그리드 */}
      <div style={{
        border: "1px solid var(--border)",
        borderRadius: 8,
        overflow: "hidden",
      }}>
        <div style={{
          display: "grid",
          gridTemplateColumns: "repeat(7, 1fr)",
          background: "var(--surface-2, #f5f5f5)",
        }}>
          {WEEKDAYS.map((w, i) => (
            <div
              key={w}
              style={{
                padding: "8px 0",
                textAlign: "center",
                fontSize: 12,
                fontWeight: 600,
                color: i === 0
                  ? "#d32f2f"
                  : i === 6
                    ? "#1565c0"
                    : "inherit",
              }}
            >
              {w}
            </div>
          ))}
        </div>

        {weekRows.map(({ dates, segs, laneCount, hiddenByCol }, wi) => (
          <div
            key={wi}
            style={{
              display: "grid",
              gridTemplateColumns: "repeat(7, minmax(0, 1fr))",
              gridTemplateRows: `24px repeat(${laneCount}, ${LANE_HEIGHT}px) minmax(${LANE_HEIGHT}px, 1fr)`, // 마지막 트랙이 남는 높이를 흡수해 날짜 칸 배경이 행 전체를 덮는다
              borderTop: "1px solid var(--border)",
              minHeight: 90,
            }}
          >
            {dates.map((dateStr, col) => {
              if (!dateStr) {
                return (
                  <div
                    key={`empty-${col}`}
                    style={{
                      gridColumn: col + 1,
                      gridRow: "1 / -1",
                      borderRight: "1px solid var(--border)",
                      background: "#fafafa",
                    }}
                  />
                );
              }

              const isToday = dateStr === todayStr;
              const dayNum = Number(dateStr.slice(8, 10));

              return (
                <div
                  key={dateStr}
                  onClick={() => openCreate(dateStr)}
                  style={{
                    gridColumn: col + 1,
                    gridRow: "1 / -1",
                    borderRight: "1px solid var(--border)",
                    padding: "4px 6px",
                    cursor: "pointer",
                    background: isToday ? "#e3f2fd" : "#fff",
                    fontSize: 12,
                    fontWeight: isToday ? 700 : 400,
                    color: col === 0
                      ? "#d32f2f"
                      : col === 6
                        ? "#1565c0"
                        : "inherit",
                  }}
                >
                  {isToday
                    ? (
                      <span style={{
                        background: "#1976d2",
                        color: "#fff",
                        borderRadius: "50%",
                        padding: "1px 5px",
                      }}>
                        {dayNum}
                      </span>
                    )
                    : dayNum}
                </div>
              );
            })}

            {segs.map(seg => {
              const color = employeeColor(seg.s.employeeId);
              const who = seg.s.employeeName || seg.s.employeeId || "";
              const label = `${barTime(seg.s, seg.continuesLeft, seg.continuesRight)}[${seg.s.scheduleType}] ${who ? `${who} · ` : ""}${seg.s.title}`;

              return (
                <div
                  key={`${seg.s.scheduleId}-${wi}`}
                  title={`${label} (${periodText(seg.s)})`}
                  onClick={(e) => {
                    e.stopPropagation();
                    openDetail(seg.s);
                  }}
                  style={{
                    gridColumn: `${seg.colS + 1} / ${seg.colE + 2}`,
                    gridRow: seg.lane + 2,
                    zIndex: 1,
                    boxSizing: "border-box",
                    height: LANE_HEIGHT - 2,
                    margin: "1px 0",
                    marginLeft: seg.continuesLeft ? 0 : 3,
                    marginRight: seg.continuesRight ? 0 : 3,
                    padding: "0 5px",
                    fontSize: 11,
                    lineHeight: `${LANE_HEIGHT - 2}px`,
                    background: color.bg,
                    color: color.fg,
                    borderRadius: `${seg.continuesLeft ? 0 : 3}px ${seg.continuesRight ? 0 : 3}px ${seg.continuesRight ? 0 : 3}px ${seg.continuesLeft ? 0 : 3}px`,
                    overflow: "hidden",
                    textOverflow: "ellipsis",
                    whiteSpace: "nowrap",
                    cursor: "pointer",
                  }}
                >
                  {label}
                </div>
              );
            })}

            {hiddenByCol.map((n, col) => n > 0 && (
              <button
                key={`more-${col}`}
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  setModal({ mode: "day", date: dates[col] });
                }}
                style={{
                  gridColumn: col + 1,
                  gridRow: laneCount + 2,
                  zIndex: 1,
                  justifySelf: "start",
                  margin: "0 6px",
                  padding: 0,
                  border: "none",
                  background: "none",
                  fontSize: 11,
                  fontWeight: 600,
                  color: "#1565c0",
                  cursor: "pointer",
                }}
              >
                +{n}
              </button>
            ))}
          </div>
        ))}
      </div>

      {/* 날짜별 전체 일정 팝업 */}
      {modal?.mode === "day" && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={e => e.stopPropagation()}
            style={{ maxWidth: 480 }}
          >
            <div className="modal__header">
              <h2>{modal.date} 일정</h2>

              <button
                className="modal__close"
                onClick={() => setModal(null)}
              >
                ✕
              </button>
            </div>

            <div className="modal__body" style={{
              display: "flex",
              flexDirection: "column",
              gap: 8,
              maxHeight: "60vh",
              overflowY: "auto",
            }}>
              {daySchedules.length === 0 && (
                <p style={{ fontSize: 13, color: "#888" }}>일정이 없습니다.</p>
              )}

              {daySchedules.map(s => {
                const color = employeeColor(s.employeeId);

                return (
                  <div
                    key={s.scheduleId}
                    onClick={() => openDetail(s)}
                    style={{
                      display: "flex",
                      alignItems: "center",
                      gap: 8,
                      padding: "6px 8px",
                      border: "1px solid var(--border)",
                      borderLeft: `6px solid ${color.bg}`,
                      borderRadius: 4,
                      cursor: "pointer",
                      fontSize: 13,
                    }}
                  >
                    <span style={{
                      background: TYPE_COLORS[s.scheduleType] || "#555",
                      color: "#fff",
                      borderRadius: 4,
                      padding: "1px 6px",
                      fontSize: 11,
                      flexShrink: 0,
                    }}>
                      {s.scheduleType}
                    </span>
                    <div style={{ minWidth: 0 }}>
                      <div style={{ fontWeight: 600 }}>
                        {s.employeeName || s.employeeId} · {s.title}
                      </div>
                      <div style={{ fontSize: 12, color: "#777" }}>
                        {periodText(s)}
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>

            <div
              className="modal__actions"
              style={{
                padding: "16px 20px",
                borderTop: "1px solid var(--border)",
                display: "flex",
                gap: 8,
                justifyContent: "flex-end",
              }}
            >
              <button
                className="btn btn--outline"
                onClick={() => setModal(null)}
              >
                닫기
              </button>

              <button
                className="btn btn--primary"
                onClick={() => openCreate(modal.date)}
              >
                이 날짜에 일정 추가
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 상세 모달 */}
      {modal?.mode === "detail" && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={e => e.stopPropagation()}
            style={{ maxWidth: 420 }}
          >
            <div className="modal__header">
              <h2 style={{
                display: "flex",
                alignItems: "center",
                gap: 8,
              }}>
                <span style={{
                  background: TYPE_COLORS[modal.data.scheduleType] || "#555",
                  color: "#fff",
                  borderRadius: 4,
                  padding: "2px 8px",
                  fontSize: 12,
                }}>
                  {modal.data.scheduleType}
                </span>
                {modal.data.title}
              </h2>

              <button
                className="modal__close"
                onClick={() => setModal(null)}
              >
                ✕
              </button>
            </div>

            <div className="modal__body" style={{
              display: "flex",
              flexDirection: "column",
              gap: 10,
            }}>
              <div>
                <span style={{ fontWeight: 600, fontSize: 13 }}>일정 ID:</span>{" "}
                {modal.data.scheduleId}
              </div>
              <div>
                <span style={{ fontWeight: 600, fontSize: 13 }}>기간:</span>{" "}
                {periodText(modal.data)}
              </div>

              {modal.data.orgId != null && (
                <div>
                  <span style={{ fontWeight: 600, fontSize: 13 }}>조직:</span>{" "}
                  {modal.data.orgName || modal.data.orgId || "—"}
                </div>
              )}

              {modal.data.employeeId && (
                <div>
                  <span style={{ fontWeight: 600, fontSize: 13 }}>
                    직원:
                  </span>{" "}
                  {modal.data.employeeName || modal.data.employeeId}
                </div>
              )}

              {modal.data.description && (
                <div>
                  <span style={{ fontWeight: 600, fontSize: 13 }}>내용:</span>
                  <br />
                  <span style={{ fontSize: 13, color: "#555" }}>
                    {modal.data.description}
                  </span>
                </div>
              )}
            </div>

            <div
              className="modal__actions"
              style={{
                padding: "16px 20px",
                borderTop: "1px solid var(--border)",
                display: "flex",
                gap: 8,
                justifyContent: "flex-end",
              }}
            >
              <button
                className="btn btn--outline"
                onClick={() => setModal(null)}
              >
                닫기
              </button>

              {admin?.employeeId && modal.data.employeeId === admin.employeeId && (
                <>
                  <button
                    className="btn btn--outline"
                    onClick={() => openEdit(modal.data)}
                  >
                    수정
                  </button>

                  <button
                    className="btn"
                    style={{
                      background: "var(--rust)",
                      color: "#fff",
                      border: "none",
                    }}
                    onClick={() => handleDelete(modal.data.scheduleId)}
                  >
                    삭제
                  </button>
                </>
              )}
            </div>
          </div>
        </div>
      )}

      {/* 등록/수정 모달 */}
      {(modal?.mode === "create" || modal?.mode === "edit") && (
        <div
          className="modal-overlay"
          onClick={() => setModal(null)}
        >
          <div
            className="modal admin-modal"
            onClick={e => e.stopPropagation()}
            style={{ maxWidth: 480 }}
          >
            <div className="modal__header">
              <h2>
                {modal.mode === "create" ? "일정 등록" : "일정 수정"}
              </h2>

              <button
                className="modal__close"
                onClick={() => setModal(null)}
              >
                ✕
              </button>
            </div>

            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {modal.mode === "edit" && (
                <label className="admin-form__field">
                  <span>일정 ID (읽기 전용)</span>
                  <input value={form.scheduleId ?? ""} readOnly disabled />
                </label>
              )}
              <label className="admin-form__field">
                <span>제목 *</span>
                <input
                  value={form.title || ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    title: e.target.value,
                  }))}
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>유형 *</span>
                <PlainSelect
                  value={form.scheduleType || "회의"}
                  options={TYPES.map((t) => ({ value: String(t), label: String(t) }))}
                  onChange={(next) => setForm(p => ({
                    ...p,
                    scheduleType: next,
                  }))}
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>시작일 *</span>
                <input
                  type="date"
                  value={form.startDate || ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    startDate: e.target.value,
                  }))}
                  required
                />
              </label>

              <label className="admin-form__field">
                <span>종료일 *</span>
                <input
                  type="date"
                  value={form.endDate || ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    endDate: e.target.value,
                  }))}
                  required
                />
              </label>

              <label className="admin-form__field admin-form__field--half">
                <span>시작 시간</span>
                <input
                  type="time"
                  value={form.startTime ? String(form.startTime).slice(0, 5) : ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    startTime: e.target.value,
                  }))}
                />
              </label>

              <label className="admin-form__field admin-form__field--half">
                <span>종료 시간</span>
                <input
                  type="time"
                  value={form.endTime ? String(form.endTime).slice(0, 5) : ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    endTime: e.target.value,
                  }))}
                />
              </label>

              <label className="admin-form__field" style={{ gridColumn: "1 / -1" }}>
                <span>직원</span>
                <input
                  value={admin?.employeeId ? `${admin.name || ""} (${admin.employeeId})`.trim() : ""}
                  readOnly
                  placeholder="로그인한 직원으로 자동 등록"
                  style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
                />
              </label>

              <label className="admin-form__field">
                <span>조직</span>
                <input
                  value={orgName}
                  readOnly
                  placeholder="로그인한 직원의 소속 조직 자동 표시"
                  style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
                />
              </label>

              <label className="admin-form__field">
                <span>내용</span>
                <textarea
                  value={form.description || ""}
                  onChange={e => setForm(p => ({
                    ...p,
                    description: e.target.value,
                  }))}
                  rows={3}
                  style={{
                    padding: "6px 8px",
                    borderRadius: 4,
                    border: "1px solid var(--border)",
                    resize: "vertical",
                  }}
                />
              </label>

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
    </div>
  );
}
