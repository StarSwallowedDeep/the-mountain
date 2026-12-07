const BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function getToken() {
  return sessionStorage.getItem("the-mountain-token");
}

function authHeaders() {
  const token = getToken();
  const headers = { "Content-Type": "application/json" };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return headers;
}

async function fetchJson(path) {
  try {
    const res = await fetch(`${BASE_URL}${path}`, {
      headers: authHeaders(),
    });

    if (!res.ok) {
      console.error(`[API] ${res.status} ${res.statusText}: ${path}`);
      return null;
    }

    if (res.status === 204) return null;

    return await res.json();
  } catch (error) {
    console.error(`[API] 요청 실패: ${path}`, error);
    return null;
  }
}

function rowsFrom(data) {
  if (data == null) return null;
  if (Array.isArray(data)) return data;
  if (Array.isArray(data.content)) return data.content;
  return [];
}

async function fetchRows(path) {
  return rowsFrom(await fetchJson(path));
}

// SKU 상품 목록: 색상, 사이즈, 재고 정보 연결에 사용
export const getProductRows = () =>
  fetchRows("/dim-product?size=500");

// 상품 카테고리
export const getCategoryRows = () =>
  fetchRows("/dim-category?size=200");

// 상품 마스터 목록
export const getProductMasterRows = () =>
  fetchRows("/product-masters");

// 상품 마스터에 연결된 SKU 옵션
export const getProductOptions = (masterProductId) =>
  fetchRows(
    `/product-options/${encodeURIComponent(masterProductId)}`
  );

// 상품 마스터 ID 기준 가격 이력 조회
export const getPriceRowsByMaster = (masterProductId) =>
  fetchRows(
    `/hist-product-price/by-product/${encodeURIComponent(masterProductId)}`
  );

export { BASE_URL };
