// 서버가 응답에 함께 내려주는 이름 필드 규칙. 백엔드 ResponseNames 의 규칙과 같은 표를 유지한다.
// 화면은 ID로 이름을 찾지 않고, 서버가 준 이름(예: orgName)을 그대로 보여준다.
const NAME_KEY_OF = Object.freeze({
  orgId: "orgName",
  parentOrgId: "parentOrgName",
  salesOrgId: "salesOrgName",
  positionId: "positionName",
  jobId: "jobName",
  storeId: "storeName",
  supplierId: "supplierName",
  materialId: "materialName",
  factoryId: "factoryName",
  brandId: "brandName",
  parentBrandId: "parentBrandName",
  // categoryId 는 백엔드에서 categoryPath 로도 매핑되며, 이 표가 아니라 categoryPath 를 직접 사용한다.
  categoryId: "categoryName",
  parentCategoryId: "parentCategoryName",
  campaignId: "campaignName",
  promotionId: "promotionName",
  targetCategoryId: "targetCategoryPath",
  couponId: "couponName",
  eventId: "eventName",
  costCenterId: "costCenterName",
  assetId: "assetName",
  policyId: "policyName",
  collectionId: "collectionName",
  employeeId: "employeeName",
  evaluatorEmployeeId: "evaluatorEmployeeName",
  inspectorEmployeeId: "inspectorEmployeeName",
  managerEmployeeId: "managerEmployeeName",
  requesterId: "requesterName",
  approverId: "approverName",
  warehouseId: "warehouseName",
  fromWarehouseId: "fromWarehouseName",
  toWarehouseId: "toWarehouseName",
  recruitChannelId: "recruitChannelName",
  channelId: "channelName",
  assignedChannelId: "assignedChannelName",
  productId: "productName",
  accountId: "accountName",
  seasonId: "seasonName",
  styleCode: "styleName",
  claimReasonCd: "claimReasonName",
  orderItemSeq: "productName",
  // 서버는 locationType 이 '창고'일 때만 이름을 채운다. 매장 위치는 이름이 null 이라 serverNameOf 가 null → ID 그대로 표시된다.
  locationId: "locationName",
});

const NAME_KEYS = new Set(Object.values(NAME_KEY_OF));

// 같은 이름 열(productName)을 여러 ID 열(productId, orderItemSeq)이 가리킬 수 있어 배열로 모은다.
const ID_KEYS_OF_NAME = Object.entries(NAME_KEY_OF).reduce((acc, [idKey, nameKey]) => {
  (acc[nameKey] ||= []).push(idKey);
  return acc;
}, {});

// 서버가 붙인 이름 열이면 true
export function isServerNameKey(key) {
  return NAME_KEYS.has(key);
}

// 이름 열(orgName)에 대응하는 ID 열 목록(orgId). 이름 열이 아니면 빈 배열
export function idKeysOfName(nameKey) {
  return ID_KEYS_OF_NAME[nameKey] ?? [];
}

// 행에서 ID 열에 보여줄 이름을 돌려준다. 서버가 이름을 주지 않았으면 null.
export function serverNameOf(row, idKey) {
  const nameKey = NAME_KEY_OF[idKey];
  if (!nameKey || !row) return null;
  const value = row[nameKey];
  return value === undefined || value === null || value === "" ? null : value;
}
