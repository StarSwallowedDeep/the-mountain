import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";
import { resolveSelectOptions } from "../config/fieldOptions";
import { kstToday } from "../utils/kstDate";
import PlainSelect from "./PlainSelect";
import YearMonthSelect from "./YearMonthSelect";

// 기본값 계산은 모두 한국 날짜(kstToday) 기준의 정수 연산으로 한다(브라우저 시간대에 의존하지 않는다).
const pad = (n) => String(n).padStart(2, "0");

function today() {
  const [y, m, d] = kstToday().split("-").map(Number);
  return { y, m, d };
}

function prevMonthParts() {
  const { y, m } = today();
  return m === 1 ? { y: y - 1, m: 12 } : { y, m: m - 1 };
}

const DEFAULTS = {
  prevMonth: () => { const p = prevMonthParts(); return `${p.y}-${pad(p.m)}`; },
  prevMonthEnd: () => { const p = prevMonthParts(); return `${p.y}-${pad(p.m)}-${pad(new Date(p.y, p.m, 0).getDate())}`; },
  yesterday: () => {
    const { y, m, d } = today();
    return new Date(Date.UTC(y, m - 1, d - 1)).toISOString().slice(0, 10);
  },
  thisYear: () => String(today().y),
  prevYear: () => String(today().y - 1),
  prevMonthYear: () => String(prevMonthParts().y),
};

const KIND_DEFAULT = { yearMonth: "prevMonth", date: "yesterday", year: "thisYear", none: null };
const KIND_BUTTON = { yearMonth: "이 달 계산", date: "이 날짜 계산", year: "이 연도 계산", none: "다시 계산" };
const KIND_PATTERN = { yearMonth: /^\d{4}-\d{2}$/, date: /^\d{4}-\d{2}-\d{2}$/, year: /^\d{4}$/ };
const KIND_REQUIRED = { yearMonth: "연월을 선택하세요.", date: "기준일을 선택하세요.", year: "연도를 선택하세요." };

function defaultPeriod(kind, name) {
  const fn = DEFAULTS[name || KIND_DEFAULT[kind]];
  return fn ? fn() : "";
}

function formatValue(value, unit) {
  const text = typeof value === "number" ? value.toLocaleString("ko-KR") : String(value);
  return unit ? `${text}${unit}` : text;
}

// result 설정(key·label·unit·optional·warn)으로 응답을 `라벨 값` 조각들로 만든다.
// optional: 값이 0 이하이거나 없으면 생략 / warn: 빨간색 / 객체 값(예: segmentCounts)은 `이름 값`으로 펼친다.
function summarize(calc, data) {
  const parts = [];
  for (const spec of calc.result || []) {
    const value = data?.[spec.key];
    if (value == null) continue;
    if (typeof value === "object") {
      for (const [name, count] of Object.entries(value)) parts.push({ text: `${name} ${formatValue(count)}` });
      continue;
    }
    if (spec.optional && !(Number(value) > 0)) continue;
    parts.push({ text: `${spec.label} ${formatValue(value, spec.unit)}`, warn: !!spec.warn });
  }
  if (calc.empty && Number(data?.[calc.empty.key]) === 0) parts.push({ text: calc.empty.message, warn: true });
  return parts;
}

/**
 * 자동 계산 화면 공통 패널. navigation.js 항목의 calc / formula / formulaApi 설정으로 그린다(DataTable 이 호출).
 * 배치: [기간 입력] [계산 버튼] [계산식 보기] 한 줄 → 오류·결과 한 줄 → 계산식 표(항목 / 계산식 / 설명).
 * calc 가 없으면 계산식 보기 버튼만, formula·formulaApi 가 없으면 계산 버튼만 나온다.
 */
export default function CalcPanel({ calc = null, formula = null, formulaApi = null, onDone, period: controlledPeriod, onPeriodChange }) {
  const kind = calc ? calc.kind || "none" : null;
  const [innerPeriod, setInnerPeriod] = useState(() => (calc ? defaultPeriod(kind, calc.default) : ""));
  // period 를 밖에서 넓기면 그 값을 쓴다(화면의 조회 연월과 계산 연월을 하나로 쓰는 경우).
  const period = controlledPeriod !== undefined ? controlledPeriod : innerPeriod;
  const setPeriod = onPeriodChange || setInnerPeriod;
  const [calculating, setCalculating] = useState(false);
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState("");
  const [showFormula, setShowFormula] = useState(false);
  const [remote, setRemote] = useState(null);

  const hasFormula = !!formula || !!formulaApi;

  // 서버가 계산식을 주는 화면(인건비: 사업주 부담 요율은 연도별로 서버가 정한다)은 처음 펼칠 때 한 번 받는다.
  useEffect(() => {
    if (!formulaApi || !showFormula || remote) return undefined;
    let cancelled = false;
    apiFetch(formulaApi)
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => { if (!cancelled) setRemote(data ?? { items: [] }); })
      .catch(() => { if (!cancelled) setRemote({ items: [] }); });
    return () => { cancelled = true; };
  }, [formulaApi, showFormula, remote]);

  async function handleCalculate() {
    if (kind !== "none" && !KIND_PATTERN[kind].test(period)) {
      setError(KIND_REQUIRED[kind]);
      return;
    }
    const target = kind === "none" ? "" : period;
    const message = (calc.confirm || "{period} 값을 다시 계산합니다.\n같은 기간의 기존 값은 삭제 후 새로 만들어집니다.")
      .replaceAll("{period}", target);
    if (!window.confirm(message)) return;
    setCalculating(true);
    setError("");
    setSummary(null);
    try {
      const query = kind === "none" ? "" : `?${calc.param}=${encodeURIComponent(period)}`;
      const res = await apiFetch(`${calc.path}${query}`, { method: "POST" });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) {
        setError(data.message || "계산에 실패했습니다.");
        return;
      }
      setSummary({ period: target, parts: summarize(calc, data) });
      if (onDone) onDone(data, target);
    } catch (e) {
      setError(e.message || "계산 중 오류가 발생했습니다.");
    } finally {
      setCalculating(false);
    }
  }

  const rows = formulaApi
    ? (remote?.items ?? []).map((it) => ({ label: it.label, expression: it.rate, description: it.description }))
    : formula || [];

  return (
    <div className="calc-panel">
      <div className="calc-panel__bar">
        {kind === "yearMonth" && (
          <div className="calc-panel__field calc-panel__field--year-month">
            <YearMonthSelect value={period} onChange={setPeriod} />
          </div>
        )}
        {kind === "year" && (
          <div className="calc-panel__field calc-panel__field--year">
            <PlainSelect
              value={period}
              options={resolveSelectOptions("recentYears").slice(0, 7).map((y) => ({ value: y, label: `${y}년` }))}
              onChange={setPeriod}
              placeholder="연도"
            />
          </div>
        )}
        {kind === "date" && (
          <div className="calc-panel__field calc-panel__field--date">
            <input type="date" value={period} onChange={(e) => setPeriod(e.target.value)} />
          </div>
        )}
        {calc && (
          <button className="btn btn--primary btn--small" onClick={handleCalculate} disabled={calculating}>
            {calculating ? "계산 중…" : calc.label || KIND_BUTTON[kind]}
          </button>
        )}
        {hasFormula && (
          <button className="btn btn--outline btn--small" onClick={() => setShowFormula((v) => !v)}>
            {showFormula ? "계산식 닫기" : "계산식 보기"}
          </button>
        )}
      </div>

      {error && <p className="calc-panel__message calc-panel__message--error">{error}</p>}

      {summary && (
        <p className="calc-panel__message">
          {summary.period ? `${summary.period} 계산 완료` : "계산 완료"}
          {summary.parts.map((part, i) => (
            <span key={i} className={part.warn ? "calc-panel__warn" : undefined}> · {part.text}</span>
          ))}
        </p>
      )}

      {showFormula && hasFormula && (
        <div className="calc-panel__formula">
          {formulaApi && remote?.year && <p className="calc-panel__formula-note">{remote.year}년 기준 (사업주 부담분)</p>}
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr><th>항목</th><th>계산식</th><th>설명</th></tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.label}>
                    <td className="calc-panel__label">{row.label}</td>
                    <td>{row.expression}</td>
                    <td>{row.description}</td>
                  </tr>
                ))}
                {rows.length === 0 && (
                  <tr><td colSpan={3}>{formulaApi && !remote ? "불러오는 중…" : "표시할 계산식이 없습니다."}</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
