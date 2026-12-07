// 직원 ID를 담는 폼 필드. 이 필드들은 직원 이름 드롭다운으로 입력받는다.
const EMPLOYEE_FIELD_KEYS = ["employeeId", "evaluatorEmployeeId", "inspectorEmployeeId"];

export function isEmployeeField(key) {
  return EMPLOYEE_FIELD_KEYS.includes(key);
}