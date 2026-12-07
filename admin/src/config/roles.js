// 계정 역할 정의. 라벨과 선택 옵션은 이 파일만 수정한다.
export const ROLE = {
  STAFF: "STAFF",
  MANAGER: "MANAGER",
  SUPER_ADMIN: "SUPER_ADMIN",
};

export const ROLES = [
  { value: ROLE.STAFF, label: "일반직원" },
  { value: ROLE.MANAGER, label: "부서관리자" },
  { value: ROLE.SUPER_ADMIN, label: "슈퍼관리자" },
];

export const ROLE_LABELS = Object.fromEntries(ROLES.map((role) => [role.value, role.label]));