import { kstToday } from "../utils/kstDate";

// 관리자 폼의 고정 선택지. 값은 서버 저장값과 정확히 같아야 한다.
const kstYear = () => Number(kstToday().slice(0, 4));

/** 연월 선택의 연도 목록: 내년부터 5년 전까지 (최신순) */
export function yearMonthYears() {
  const thisYear = kstYear();
  return Array.from({ length: 7 }, (_, i) => String(thisYear + 1 - i));
}

/**
 * select 필드의 options가 문자열이면 목록으로 풀어 준다. 연도는 한국 시간 기준이다.
 * recentYears: 올해부터 10년치 / fiscalYears: 3년 뒤~2년 전(미래 계획 포함) / seasonYears: 내후년부터 12년치 / months: 1~12월
 */
export function resolveSelectOptions(options) {
  const thisYear = kstYear();
  if (options === "recentYears") {
    return Array.from({ length: 10 }, (_, i) => String(thisYear - i));
  }
  if (options === "fiscalYears") {
    return Array.from({ length: 6 }, (_, i) => String(thisYear + 3 - i));
  }
  if (options === "seasonYears") {
    return Array.from({ length: 12 }, (_, i) => String(thisYear + 2 - i));
  }
  if (options === "months") {
    return Array.from({ length: 12 }, (_, i) => String(i + 1));
  }
  if (options === "materialUnits") {
    return MATERIAL_UNIT_OPTIONS;
  }
  if (options === "claimReasons") {
    return CLAIM_REASON_OPTIONS;
  }
  return Array.isArray(options) ? options : [];
}

// 소재 단위. 공급업체 단가용이며 서버 ValidationPatterns.MATERIAL_UNIT 의 허용 값과 같아야 한다.
export const MATERIAL_UNIT_OPTIONS = ["m", "개", "kg", "yd", "롤", "set"];

export const ACTIVE_YN_OPTIONS = [
  { value: "Y", label: "활성" },
  { value: "N", label: "비활성" },
];

export const SEASON_HALF_OPTIONS = ["SS", "FW"];
export const SIZE_TYPE_OPTIONS = ["의류", "신발", "기타"];
export const PROMOTION_TYPE_OPTIONS = [
  { value: "FIXED_PRICE", label: "상품별 고정 행사 가격" },
  { value: "PERCENTAGE", label: "일괄 할인율" },
];
export const PROMOTION_ACTIVE_OPTIONS = [
  { value: "Y", label: "활성" },
  { value: "N", label: "중지" },
];
export const ORG_LEVEL_OPTIONS = [
  { value: "본부", label: "본부" },
  { value: "팀", label: "팀" },
];
export const VISIBILITY_YN_OPTIONS = [
  { value: "Y", label: "노출" },
  { value: "N", label: "숨김" },
];
export const GENDER_OPTIONS = [
  { value: "M", label: "남성" },
  { value: "F", label: "여성" },
];
export const ACCOUNT_TYPE_OPTIONS = [
  { value: "자산", label: "자산 (AST)" },
  { value: "부채", label: "부채 (LIA)" },
  { value: "자본", label: "자본 (EQT)" },
  { value: "수익", label: "수익/매출 (REV)" },
  { value: "비용", label: "비용" },
];
export const ATTENDANCE_STATUS_OPTIONS = [
  { value: "정상", label: "정상" },
  { value: "지각", label: "지각" },
  { value: "결근", label: "결근" },
];
export const APPROVAL_STATUS_OPTIONS = ["기안", "상신", "승인", "반려", "취소"].map((v) => ({ value: v, label: v }));
export const BRAND_KIND_OPTIONS = ["상위 브랜드", "하위 브랜드"];
export const CHANNEL_TYPE_OPTIONS = ["자사몰", "편집샵", "백화점", "아울렛", "로드샵"];
export const STORE_GRADE_OPTIONS = ["A", "B", "C"];
export const EVENT_TYPE_OPTIONS = ["시즌세일", "블프", "창립기념", "공동구매"];
export const CAMPAIGN_TYPE_OPTIONS = ["이메일", "SMS", "SNS광고", "검색광고"];
// 취소·반품·교환 사유 코드. 서버 ClaimReasonCodes 와 같아야 한다.
export const CLAIM_REASON_OPTIONS = [
  { value: "CUSTOMER", label: "주문취소" },
  { value: "DEFECT", label: "상품 불량" },
  { value: "MISSHIP", label: "오배송" },
  { value: "CHANGE_MIND", label: "단순 변심" },
];
export const FIXED_ASSET_CATEGORY_OPTIONS = ["건물", "기계장치", "차량운반구", "비품", "기타"];
// 쿠폰 일괄 발급 대상(서버 AdminEventsService 가 받는 targetType 값)과 등급·세그먼트 선택지.
export const COUPON_TARGET_TYPE_OPTIONS = [
  { value: "ALL", label: "전체 활성 고객" },
  { value: "GRADE", label: "등급 기준" },
  { value: "SEGMENT", label: "세그먼트 기준" },
  { value: "CUSTOMER", label: "특정 고객 한 명" },
];
export const CUSTOMER_GRADE_OPTIONS = ["BRONZE", "SILVER", "GOLD", "VIP"];
export const CUSTOMER_SEGMENT_OPTIONS = ["VIP", "단골", "잠재", "이탈위험", "신규"];
// 계정 분류: 손익계산서 항목을 정한다(저장값은 서버 ProfitLossAccountRules 와 같아야 한다).
export const ACCOUNT_REVENUE_CATEGORY_OPTIONS = [
  { value: "영업수익", label: "영업수익" },
  { value: "영업외수익", label: "영업외수익" },
];
export const ACCOUNT_EXPENSE_CATEGORY_OPTIONS = [
  { value: "COGS", label: "매출원가 (COGS)" },
  { value: "LABOR", label: "인건비 (LABOR)" },
  { value: "MKT", label: "마케팅비 (MKT)" },
  { value: "GEN", label: "판관비 (GEN)" },
  { value: "영업외비용", label: "영업외비용" },
  { value: "법인세비용", label: "법인세비용" },
];
