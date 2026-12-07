import { ROLE } from "../config/roles";
import { STORAGE_TOKEN_KEY, STORAGE_USER_KEY } from "../config/storage";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function getToken() {
  return sessionStorage.getItem(STORAGE_TOKEN_KEY);
}

function authHeaders() {
  const token = getToken();
  const headers = { "Content-Type": "application/json" };
  if (token) headers["Authorization"] = `Bearer ${token}`;
  return headers;
}

const EMPLOYEE_ADMIN_PATH = "/admin/employees";

// 역할별 변경 권한. SUPER_ADMIN: 전체 / MANAGER: 조회·등록만 / STAFF: 조회만(그룹웨어는 예외로 모든 역할이 가능).
// 본인 출퇴근 기록은 모든 역할이 가능하다.
// 그룹웨어(전자결재·일정)는 모든 직원이 쓰는 업무라 역할로 막지 않는다(기안자·결재자·일정 주인 권한은 서버가 검사한다).
const SELF_SERVICE_PATHS = ["/fact-attendance/check-in", "/fact-attendance/check-out", "/admin/groupware/approvals", "/fact-schedule"];
const READ_METHODS = ["GET", "HEAD"];

function getCurrentRole() {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_USER_KEY))?.role ?? null;
  } catch {
    return null;
  }
}

function checkRolePermission(path, options) {
  const role = getCurrentRole();
  const method = String(options.method || "GET").toUpperCase();

  if (READ_METHODS.includes(method) || !role || role === ROLE.SUPER_ADMIN) return null;
  if (SELF_SERVICE_PATHS.some((p) => path.startsWith(p))) return null;

  if (role === ROLE.STAFF) return "일반 직원은 조회만 가능합니다.";

  if (role === ROLE.MANAGER) {
    if (method !== "POST") return "부서관리자는 수정·삭제 권한이 없습니다.";
    if (path.startsWith(EMPLOYEE_ADMIN_PATH)) return "직원 정보 생성은 슈퍼관리자만 가능합니다.";
  }

  return null;
}
// 어드민 인증 fetch 래퍼. FormData는 Content-Type을 브라우저가 정하도록 JSON 헤더를 붙이지 않는다.
export async function apiFetch(path, options = {}) {
  const denied = checkRolePermission(path, options);
  if (denied) {
    return new Response(JSON.stringify({ message: denied }), {
      status: 403,
      headers: { "Content-Type": "application/json" },
    });
  }
  const baseHeaders = authHeaders();
  if (typeof FormData !== "undefined" && options.body instanceof FormData) {
    delete baseHeaders["Content-Type"];
  }
  const res = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers: { ...baseHeaders, ...(options.headers || {}) },
  });

  if (res.status === 401) {
    sessionStorage.removeItem(STORAGE_TOKEN_KEY);
    sessionStorage.removeItem(STORAGE_USER_KEY);
    window.location.href = "/login";
    return res;
  }

  return res;
}

// params: 목록 필터 등 추가 쿼리 파라미터 (값이 비어 있으면 붙이지 않는다)
export async function listResource(resource, { page = 0, size = 20, params = {} } = {}) {
  try {
    const query = new URLSearchParams({ page, size });
    Object.entries(params).forEach(([k, v]) => { if (v !== "" && v != null) query.set(k, v); });
    const res = await apiFetch(`/${resource}?${query}`);

    if (!res.ok) return null;

    const data = await res.json();

    return {
      rows: data.content ?? (Array.isArray(data) ? data : []),
      totalElements: data.totalElements ?? (Array.isArray(data) ? data.length : 0),
      totalPages: data.totalPages ?? 1,
    };
  } catch {
    return null;
  }
}

export async function createEmployee(employeeData) {
  const res = await apiFetch(EMPLOYEE_ADMIN_PATH, {
    method: "POST",
    body: JSON.stringify(employeeData),
  });

  const data = await res.json().catch(() => ({}));

  if (!res.ok) {
    throw new Error(data.message || "직원 계정 생성 실패");
  }

  return data;
}



// 서버가 내려주는 /uploads/... 이미지 경로를 백엔드 주소와 합쳐 화면에 쓸 수 있는 URL로 만든다.
export function resolveImageUrl(imageUrl) {
  if (!imageUrl) return "";
  if (/^https?:\/\//i.test(imageUrl)) return imageUrl;
  return BASE_URL.replace(/\/api\/?$/, "") + (imageUrl.startsWith("/") ? imageUrl : `/${imageUrl}`);
}

async function adminJsonRequest(path, options = {}) {
  const res = await apiFetch(path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
  });

  const data = await res.json().catch(() => ({}));

  if (!res.ok) {
    throw new Error(data.message || "요청 처리에 실패했습니다.");
  }

  return data;
}

export async function updateEmployee(employeeId, payload) {
  return adminJsonRequest(`${EMPLOYEE_ADMIN_PATH}/${encodeURIComponent(employeeId)}`, {
    method: "PUT",
    body: JSON.stringify(payload),
  });
}

export async function terminateEmployee(employeeId, payload) {
  return adminJsonRequest(`${EMPLOYEE_ADMIN_PATH}/${encodeURIComponent(employeeId)}/termination`, {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function deleteEmployee(employeeId) {
  return adminJsonRequest(`${EMPLOYEE_ADMIN_PATH}/${encodeURIComponent(employeeId)}`, {
    method: "DELETE",
  });
}

// 직원 통합 상세정보 조회
export async function getEmployeeDetail(employeeId) {
  return adminJsonRequest(
    `${EMPLOYEE_ADMIN_PATH}/${encodeURIComponent(employeeId)}`
  );
}
