package com.themountain.api.service.support;

import com.themountain.api.exception.BusinessRuleException;
import java.util.Map;

/** 취소·반품·교환 사유 코드. 쇼핑몰이 보내는 고정 4종만 쓰며 별도 마스터 테이블은 없다. */
public final class ClaimReasonCodes {
    public static final Map<String, String> NAMES = Map.of(
            "CUSTOMER", "주문취소",
            "DEFECT", "상품 불량",
            "MISSHIP", "오배송",
            "CHANGE_MIND", "단순 변심");

    private ClaimReasonCodes() {}

    /** 값이 비어 있으면 검사하지 않는다. */
    public static void check(String code) {
        if (code == null || code.isBlank()) return;
        if (!NAMES.containsKey(code)) {
            throw BusinessRuleException.badRequest("선택한 클레임 사유를 찾을 수 없습니다.");
        }
    }
}
