import { apiFetch } from "./client";

async function request(path, options = {}) {
  const response = await apiFetch(path, options);
  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    const message =
      data?.message ||
      data?.detail ||
      (typeof data === "string" ? data : null) ||
      `요청에 실패했습니다. (HTTP ${response.status})`;

    throw new Error(message);
  }

  return data;
}

function jsonOptions(method, body) {
  return {
    method,
    headers: { "Content-Type": "application/json" },
    ...(body === undefined ? {} : { body: JSON.stringify(body) }),
  };
}

// 프로모션 상세
export function getPromotion(promotionId) {
  return request(`/promotions/${encodeURIComponent(promotionId)}`);
}

// 프로모션 등록
export function createPromotion(payload) {
  return request("/promotions", jsonOptions("POST", payload));
}

// 프로모션 수정
export function updatePromotion(promotionId, payload) {
  return request(
    `/promotions/${encodeURIComponent(promotionId)}`,
    jsonOptions("PUT", payload)
  );
}

// 프로모션 삭제
export function deletePromotion(promotionId) {
  return request(
    `/promotions/${encodeURIComponent(promotionId)}`,
    { method: "DELETE" }
  );
}

// 프로모션 상품 목록
export function getPromotionProducts(promotionId) {
  return request(
    `/promotions/${encodeURIComponent(promotionId)}/products`
  );
}

// 프로모션 상품 등록
export function addPromotionProduct(promotionId, payload) {
  return request(
    `/promotions/${encodeURIComponent(promotionId)}/products`,
    jsonOptions("POST", payload)
  );
}

// 프로모션 상품 삭제
export function removePromotionProduct(
  promotionId,
  masterProductId
) {
  return request(
    `/promotions/${encodeURIComponent(promotionId)}/products/${encodeURIComponent(masterProductId)}`,
    { method: "DELETE" }
  );
}
