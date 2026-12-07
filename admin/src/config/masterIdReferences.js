import { apiFetch, listResource } from "../api/client";

// Long 내부 식별자를 참조하는 화면에서는 ID 대신 실제 명칭을 표시하고,
// API 요청에는 선택한 숫자형 ID를 전달한다.
export const MASTER_ID_REFERENCES = {
  brandId: {
    resource: "dim-brand",
    valueField: "brandId",
    labelField: "brandName",
    label: "브랜드",
  },
  parentBrandId: {
    resource: "dim-brand",
    valueField: "brandId",
    labelField: "brandName",
    label: "상위 브랜드",
    isNull: ["parentBrandId"],
    excludeSelf: true,
  },
  campaignId: {
    resource: "dim-campaign",
    valueField: "campaignId",
    labelField: "campaignName",
    label: "캠페인",
  },
  categoryId: {
    resource: "dim-category",
    valueField: "categoryId",
    labelField: "categoryName",
    label: "카테고리",
    parentNameField: "parentCategoryName",
    leafOnly: true,
    showId: true,
  },
  targetCategoryId: {
    // 이벤트 집계 대상 카테고리: 대분류도 고를 수 있어(하위 중분류 포함 집계) leafOnly 를 쓰지 않는다.
    resource: "dim-category",
    valueField: "categoryId",
    labelField: "categoryName",
    label: "대상 카테고리",
    parentNameField: "parentCategoryName",
  },
  seasonId: {
    resource: "dim-season",
    valueField: "seasonId",
    labelField: "seasonName",
    label: "시즌",
    type: "String",
  },
  parentCategoryId: {
    resource: "dim-category",
    valueField: "categoryId",
    labelField: "categoryName",
    label: "상위 카테고리",
    filters: { categoryLevel: "대" },
  },
  collectionId: {
    resource: "dim-collection",
    valueField: "collectionId",
    labelField: "collectionName",
    label: "컬렉션",
  },
  couponId: {
    resource: "dim-coupon",
    valueField: "couponId",
    labelField: "couponName",
    label: "쿠폰",
  },
  eventId: {
    resource: "dim-event",
    valueField: "eventId",
    labelField: "eventName",
    label: "이벤트",
  },
  factoryId: {
    resource: "dim-factory",
    valueField: "factoryId",
    labelField: "factoryName",
    label: "공장",
  },
  salesOrgId: {
    resource: "dim-sales-org",
    valueField: "salesOrgId",
    labelField: "orgName",
    label: "영업 조직",
  },
  costCenterId: {
    resource: "dim-cost-center",
    valueField: "costCenterId",
    labelField: "costCenterName",
    label: "비용센터",
    type: "String",
  },
  assetId: {
    resource: "dim-fixed-asset",
    valueField: "assetId",
    labelField: "assetName",
    label: "고정자산",
    type: "String",
  },
  materialId: {
    resource: "dim-material",
    valueField: "materialId",
    labelField: "materialName",
    label: "소재",
  },
  storeId: {
    resource: "dim-store",
    valueField: "storeId",
    labelField: "storeName",
    label: "매장",
  },
  supplierId: {
    resource: "dim-supplier",
    valueField: "supplierId",
    labelField: "supplierName",
    label: "공급업체",
  },
  warehouseId: {
    resource: "dim-warehouse",
    valueField: "warehouseId",
    labelField: "warehouseName",
    label: "창고",
    type: "String",
    detailFields: ["sellableText"],
  },
  channelId: {
    resource: "dim-channel",
    valueField: "channelId",
    labelField: "channelName",
    label: "채널",
    type: "String",
  },
  productId: {
    resource: "dim-product",
    valueField: "productId",
    labelField: "productName",
    label: "상품",
    type: "String",
    detailFields: ["color", "size"],
  },
  styleCode: {
    resource: "dim-product-style",
    valueField: "styleCode",
    labelField: "styleName",
    label: "상품 스타일",
    type: "String",
    showId: true,
  },
  customerId: {
    resource: "dim-customer",
    valueField: "customerId",
    labelField: "name",
    label: "고객",
    type: "String",
    showId: true,
  },
  accountId: {
    resource: "dim-account",
    valueField: "accountId",
    labelField: "accountName",
    label: "계정",
    type: "String",
  },
  employeeId: {
    resource: "dim-employee",
    valueField: "employeeId",
    labelField: "name",
    label: "직원",
    type: "String",
    showId: true,
  },
  positionId: {
    resource: "dim-position",
    valueField: "positionId",
    labelField: "positionName",
    label: "직급",
  },
  orgId: {
    resource: "dim-organization",
    valueField: "orgId",
    labelField: "orgName",
    label: "조직",
  },
  parentOrgId: {
    resource: "dim-organization",
    valueField: "orgId",
    labelField: "orgName",
    label: "상위 본부",
    filters: { orgLevel: "본부" },
  },
  jobId: {
    resource: "dim-job",
    valueField: "jobId",
    labelField: "jobName",
    label: "직무",
  },
  recruitChannelId: {
    resource: "dim-recruit-channel",
    valueField: "channelId",
    labelField: "channelName",
    label: "채용 채널",
    type: "String",
  },
  reasonCode: {
    resource: "dim-termination-reason",
    valueField: "reasonCode",
    labelField: "reasonName",
    label: "퇴직 사유",
    type: "String",
  },
  masterProductId: {
    // 상품 마스터 목록은 어드민 전용 페이지 경로(listPath)로 받는다(인터셉터 ADMIN_LIST_ALIASES 에 dim-product-master 로 등록됨).
    resource: "dim-product-master",
    listPath: "product-masters/page",
    itemPath: "product-masters",
    valueField: "masterProductId",
    labelField: "productName",
    suffixField: "styleCode",
    label: "상품",
    type: "String",
  },
  promotionId: {
    // 프로모션 목록은 어드민 페이지 경로(listPath)로 받는다(인터셉터 ADMIN_LIST_ALIASES 에 dim-promotion 으로 등록됨).
    resource: "dim-promotion",
    listPath: "promotions/page",
    itemPath: "promotions",
    valueField: "promotionId",
    labelField: "promotionName",
    label: "프로모션",
  },
  policyId: {
    resource: "dim-price-policy",
    valueField: "policyId",
    labelField: "policyName",
    label: "단가 정책",
  },
  returnId: {
    resource: "fact-return",
    valueField: "returnId",
    labelParts: ["status", "returnDate", "qty"],
    label: "반품",
  },
  // 이름이 없는 번호형 ID는 labelParts(번호 뒤에 붙일 필드 목록)로 구분한다.
  orderId: {
    resource: "fact-sales-order",
    valueField: "orderId",
    labelParts: ["status", "netAmount"],
    label: "주문",
    type: "String",
  },
  prodOrderId: {
    resource: "fact-production-order",
    valueField: "prodOrderId",
    labelParts: ["status", "orderQty"],
    label: "생산 지시",
    type: "String",
  },
  lotId: {
    resource: "fact-production-lot",
    valueField: "lotId",
    labelParts: ["prodOrderId", "lotQty"],
    label: "생산 로트",
    type: "String",
  },
  poId: {
    resource: "fact-purchase-order",
    valueField: "poId",
    labelParts: ["supplierName", "orderDate", "totalAmount"],
    label: "구매 주문",
    type: "String",
  },
  invoiceId: {
    resource: "fact-purchase-invoice",
    valueField: "invoiceId",
    labelParts: ["supplierInvoiceNo", "supplierName", "invoiceDate", "amount"],
    label: "구매 인보이스",
    type: "String",
  },
  deliveryId: {
    resource: "fact-delivery",
    valueField: "deliveryId",
    labelParts: ["orderId", "status"],
    label: "배송",
    type: "String",
  },
  journalId: {
    resource: "fact-journal",
    valueField: "journalId",
    labelParts: ["description"],
    // 분개 등록 폼에는 작성중 전표만 보여 준다(확정된 전표는 분개를 바꿀 수 없음).
    onlyWhen: { field: "status", equals: "작성중" },
    label: "전표",
    type: "String",
  },
  fromWarehouseId: {
    resource: "dim-warehouse",
    valueField: "warehouseId",
    labelField: "warehouseName",
    label: "출발 창고",
    type: "String",
    detailFields: ["sellableText"],
  },
  toWarehouseId: {
    resource: "dim-warehouse",
    valueField: "warehouseId",
    labelField: "warehouseName",
    label: "도착 창고",
    type: "String",
    detailFields: ["sellableText"],
  },
};

// 폼 값을 API로 보낼 값으로 바꾼다. 비어 있으면 null, String 타입은 문자열, 그 외는 숫자.
export function toReferenceValue(key, value) {
  if (value === "" || value === null || value === undefined) return null;
  return MASTER_ID_REFERENCES[key]?.type === "String" ? String(value) : Number(value);
}

// 드롭다운에 보여줄 이름. 이름이 겹치는 마스터(showId)는 "이름 (ID)"로, 상위 항목이 있는 마스터(parentNameField)는 "상위 > 이름"으로 구분한다.
export function referenceOptionLabel(key, option) {
  const config = MASTER_ID_REFERENCES[key];
  if (config?.labelParts) {
    const parts = config.labelParts
      .map((field) => formatLabelPart(option?.[field]))
      .filter(Boolean);
    return [option?.[config.valueField], ...parts].join(" · ");
  }
  const name = option?.[config?.labelField];
  if (!name) return "명칭 확인 불가";
  const parentName = config.parentNameField ? option?.[config.parentNameField] : null;
  const text = parentName ? `${parentName} > ${name}` : name;
  const details = (config.detailFields ?? []).map((field) => option?.[field]).filter(Boolean);
  const named = details.length ? `${text} · ${details.join(" / ")}` : text;
  const suffix = config.suffixField ? option?.[config.suffixField] : (config.showId ? option[config.valueField] : null);
  return suffix ? `${named} (${suffix})` : named;
}

function formatLabelPart(value) {
  if (value === null || value === undefined || value === "") return "";
  return typeof value === "number" ? value.toLocaleString("ko-KR") : String(value);
}

const sourceCache = new Map();

/**
 * 참조(ID) 드롭다운용 서버 검색 소스. SearchableSelect 의 source 로 넘긴다.
 * load: GET /api/{resource}?q=&page=&size= 한 페이지(검색어는 서버가 이름·ID 로 찾는다).
 * resolve: 선택된 ID 의 이름을 GET /api/{resource}/{id} 로 찾는다(불러온 페이지에 없어도 이름이 보인다).
 * 같은 key·params 는 같은 객체를 돌려줘 렌더마다 새로 만들지 않는다.
 * params 는 목록 요청에 덧붙일 쿼리. 사용여부(activeField)는 서버 필터(eq.열=Y)로 N 을 빼고,
 * 등록 항목의 filters({열: 값})는 eq.열=값, onlyWhen(status)은 status 파라미터, leafOnly(카테고리: 하위가 없는 것만)는 leafOnly=true, isNull(["열"])은 isNull.열=true(그 열이 NULL 인 행만),
 * excludeSelf 는 호출 쪽이 넘긴 excludeId 를 excludeId=값(그 PK 행 제외)으로 서버가 거른다.
 * 선택된 값이 N 처럼 목록에서 빠져도 resolve 로 이름은 보인다(수정 폼에서 값이 사라지지 않는다).
 */
export function referenceSource(key, { params = {}, excludeId } = {}) {
  const config = MASTER_ID_REFERENCES[key];
  if (!config) return null;
  const excludeValue = config.excludeSelf && excludeId != null && excludeId !== "" ? String(excludeId) : null;
  const cacheKey = `${key}|${JSON.stringify(params)}|${excludeValue ?? ""}`;
  if (sourceCache.has(cacheKey)) return sourceCache.get(cacheKey);

  const requestParams = { ...params };
  if (config.onlyWhen?.field === "status") requestParams.status = config.onlyWhen.equals;
  if (config.activeField) requestParams[`eq.${config.activeField}`] = "Y";
  Object.entries(config.filters ?? {}).forEach(([column, value]) => { requestParams[`eq.${column}`] = value; });
  if (config.leafOnly) requestParams.leafOnly = "true";
  (config.isNull ?? []).forEach((column) => { requestParams[`isNull.${column}`] = "true"; });
  if (excludeValue) requestParams.excludeId = excludeValue;

  const source = {
    async load({ q, page, size }) {
      const result = await listResource(config.listPath ?? config.resource, { page, size, params: { ...requestParams, q } });
      if (!result) throw new Error(`${config.label} 목록을 불러오지 못했습니다.`);
      const options = result.rows.map((row) => ({ value: String(row[config.valueField]), label: referenceOptionLabel(key, row) }));
      return { options, hasMore: page + 1 < result.totalPages };
    },
    async resolve(value) {
      try {
        const res = await apiFetch(`/${config.itemPath ?? config.resource}/${encodeURIComponent(String(value))}`);
        return res.ok ? referenceOptionLabel(key, await res.json()) : null;
      } catch {
        return null;
      }
    },
  };
  sourceCache.set(cacheKey, source);
  return source;
}
