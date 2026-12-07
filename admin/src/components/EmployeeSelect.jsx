import { referenceSource } from "../config/masterIdReferences";
import SearchableSelect from "./SearchableSelect";

// 직원 이름(ID) 드롭다운. 서버 검색(20건씩 스크롤 로딩, 입력하면 서버에서 이름·ID로 검색). 저장되는 값은 employeeId.
export default function EmployeeSelect({ value, onChange, required = false, disabled = false }) {
  return (
    <SearchableSelect
      value={value ?? ""}
      source={referenceSource("employeeId")}
      onChange={onChange}
      placeholder="직원을 선택하세요"
      required={required}
      disabled={disabled}
    />
  );
}
