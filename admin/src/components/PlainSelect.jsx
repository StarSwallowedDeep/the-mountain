import { useState } from "react";

/**
 * 고정 선택지(Y/N, 유형, 상태 등 코드에 적어 둔 목록) 선택. 검색형(SearchableSelect)과 같은 입력칸·목록 모양이고 글자 입력만 막는다.
 * 값은 문자열로 주고받는다. 현재 값이 선택지에 없으면(과거 데이터) 값 그대로 표시해 저장 시 지워지지 않게 한다.
 * 다른 테이블을 가리키는 ID 선택은 이 컴포넌트가 아니라 SearchableSelect(source)를 쓴다.
 */
export default function PlainSelect({ value, options, onChange, placeholder = "선택하세요", required = false, disabled = false, className = "", style }) {
  const [open, setOpen] = useState(false);
  const current = value == null ? "" : String(value);
  const selected = options.find((option) => String(option.value) === current);
  const selectedLabel = current ? (selected ? selected.label : current) : "";

  function choose(next) {
    onChange(next);
    setOpen(false);
  }

  return (
    <div className={`searchable-select searchable-select--plain${className ? ` ${className}` : ""}`} style={style}>
      <input
        type="text"
        value={selectedLabel}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        autoComplete="off"
        onChange={() => {}}
        onFocus={() => setOpen(true)}
        onClick={() => setOpen(true)}
        onBlur={() => setOpen(false)}
        onKeyDown={(e) => {
          if (e.key === "Escape") { setOpen(false); e.currentTarget.blur(); return; }
          if (e.key === "Enter" || e.key === " ") { e.preventDefault(); setOpen(true); return; }
          if (e.key.length === 1 && !e.ctrlKey && !e.metaKey) e.preventDefault();
        }}
      />
      {open && !disabled && (
        <ul className="searchable-select__list" role="listbox" onClick={(e) => e.preventDefault()}>
          {!required && current && (
            <li className="searchable-select__item searchable-select__item--clear" onMouseDown={(e) => { e.preventDefault(); choose(""); }}>
              선택 해제
            </li>
          )}
          {options.map((option) => (
            <li
              key={option.value}
              role="option"
              className={`searchable-select__item${String(option.value) === current ? " is-selected" : ""}`}
              onMouseDown={(e) => { e.preventDefault(); choose(String(option.value)); }}
            >
              {option.label}
            </li>
          ))}
          {options.length === 0 && <li className="searchable-select__empty">선택할 항목이 없습니다.</li>}
        </ul>
      )}
    </div>
  );
}
