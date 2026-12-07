import { MASTER_ID_REFERENCES, referenceSource } from "../config/masterIdReferences";
import { resolveSelectOptions } from "../config/fieldOptions";
import PlainSelect from "./PlainSelect";
import SearchableSelect from "./SearchableSelect";
import YearMonthSelect from "./YearMonthSelect";

function normalizeOptions(options) {
  return (options ?? []).map((option) =>
    typeof option === "object" ? option : { value: option, label: option }
  );
}

/**
 * 마스터 등록·수정 폼의 입력 한 칸.
 * 참조(reference) → 서버 검색 드롭다운(20건씩 스크롤 로딩, 입력하면 서버 검색), select → 고정 선택지(검색형과 같은 디자인의 PlainSelect), 그 외 → 입력창.
 * 현재 값이 선택지에 없으면(과거 데이터) 사라지지 않도록 그대로 남긴다.
 */
export default function MasterFormField({ field, form, setForm, mode, disabled, children }) {
  if (field.showWhen && form[field.showWhen.field] !== field.showWhen.equals) return null;
  const reference = field.reference ? MASTER_ID_REFERENCES[field.key] : null;
  const current = form[field.key];
  const isDisabled = disabled ?? (mode === "edit" && !!field.readonlyOnEdit);
  const onChange = (e) => setForm((prev) => ({ ...prev, [field.key]: e.target.value }));
  const currentText = current == null ? "" : String(current);

  let control;
  if (field.auto) {
    // 서버가 채우는 값: 회색 읽기 전용으로 보여 주고 입력은 막는다(필수 아님, 요청에서도 제외).
    control = (
      <input
        type="text"
        value={currentText}
        placeholder={field.placeholder || ""}
        readOnly
        style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }}
      />
    );
  } else if (reference) {
    control = (
      <SearchableSelect
        value={current}
        source={referenceSource(field.key, { excludeId: mode === "edit" ? form[reference.valueField] : null })}
        onChange={(next) => setForm((prev) => ({ ...prev, [field.key]: next }))}
        placeholder={`${reference.label}을(를) 검색하세요`}
        required={field.required}
        disabled={isDisabled}
      />
    );
  } else if (field.type === "yearMonth") {
    control = (
      <YearMonthSelect
        value={current}
        onChange={(next) => setForm((prev) => ({ ...prev, [field.key]: next }))}
        required={field.required}
        disabled={isDisabled}
      />
    );
  } else if (field.type === "select") {
    const options = normalizeOptions(resolveSelectOptions(field.options)).map((option) => ({ value: String(option.value), label: String(option.label) }));
    control = (
      <PlainSelect
        value={currentText}
        options={options}
        onChange={(next) => setForm((prev) => ({ ...prev, [field.key]: next }))}
        required={field.required}
        disabled={isDisabled}
      />
    );
  } else {
    control = (
      <input
        type={field.type || "text"}
        value={current ?? ""}
        placeholder={field.placeholder || ""}
        onChange={onChange}
        required={field.required}
        disabled={isDisabled}
      />
    );
  }

  return (
    <label className={field.inline ? "admin-form__field admin-form__field--half" : "admin-form__field"}>
      <span>{field.label}{!field.auto && (field.required || field.starred) && " *"}</span>
      {control}
      {children}
    </label>
  );
}
