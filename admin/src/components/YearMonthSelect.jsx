import { useEffect, useState } from "react";
import { yearMonthYears } from "../config/fieldOptions";
import SearchableSelect from "./SearchableSelect";

const MONTHS = Array.from({ length: 12 }, (_, i) => String(i + 1).padStart(2, "0"));

function parse(value) {
  const match = /^(\d{4})-(\d{2})/.exec(String(value ?? ""));
  return match ? [match[1], match[2]] : ["", ""];
}

/**
 * 연월(YYYY-MM) 입력. 연도와 월을 각각 고르고, 둘 다 골랐을 때만 값("YYYY-MM")을 내보낸다.
 * 연월은 모든 화면이 이 컴포넌트 하나로 입력한다(직접 타이핑 금지).
 */
export default function YearMonthSelect({ value, onChange, required, disabled }) {
  const [year, setYear] = useState(() => parse(value)[0]);
  const [month, setMonth] = useState(() => parse(value)[1]);

  // 수정 모달처럼 바깥에서 완전한 값이 들어오면 맞춘다. 비어 있는 값은 사용자가 고르는 중일 수 있어 건드리지 않는다.
  useEffect(() => {
    const [y, m] = parse(value);
    if (y && m) {
      setYear(y);
      setMonth(m);
    }
  }, [value]);

  function change(nextYear, nextMonth) {
    setYear(nextYear);
    setMonth(nextMonth);
    onChange(nextYear && nextMonth ? `${nextYear}-${nextMonth}` : "");
  }

  const years = yearMonthYears();
  if (year && !years.includes(year)) years.push(year); // 과거 데이터의 연도도 그대로 보이게 한다

  return (
    <div className="year-month-select">
      <SearchableSelect
        value={year}
        options={years.map((y) => ({ value: y, label: `${y}년` }))}
        onChange={(next) => change(next, month)}
        placeholder="연도"
        required={required}
        disabled={disabled}
      />
      <SearchableSelect
        value={month}
        options={MONTHS.map((m) => ({ value: m, label: `${Number(m)}월` }))}
        onChange={(next) => change(year, next)}
        placeholder="월"
        required={required}
        disabled={disabled}
      />
    </div>
  );
}
