package com.themountain.api.dto.claim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimRequest {

    @NotBlank(message = "신청 유형은 필수입니다.")
    private String claimType;  // 취소 / 반품 / 교환

    @NotBlank(message = "사유를 입력해주세요.")
    private String reason;

    private String claimReasonCd;  // 사유 코드 (CUSTOMER/DEFECT/MISSHIP/CHANGE_MIND, ClaimReasonCodes)

    private List<Long> orderItemSeqs;  // 반품/교환 시 대상 아이템 seq 목록

    /** 반품/교환 수량(주문 상품 순번별). 없으면 그 품목의 남은 수량 전부. */
    private Map<Long, Integer> quantities;

    /** 교환 신청 시 주문 상품 순번별 교환 대상 SKU(product_id). */
    private Map<Long, String> exchangeProductIds;
}
