package com.themountain.api.dto.promotion;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 프로모션 조회 응답 DTO.
 */
@Data
public class DimPromotionResponse {

    private Long promotionId;

    private String promotionName;

    /**
     * FIXED_PRICE 또는 PERCENTAGE
     */
    private String promotionType;

    /**
     * 일괄 할인율.
     * FIXED_PRICE 방식에서는 null.
     */
    private BigDecimal discountRate;

    private LocalDate startDate;

    private LocalDate endDate;

    private String description;

    /**
     * 활성 여부: Y 또는 N
     */
    private String isActive;

    /**
     * SCHEDULED, ACTIVE, ENDED, INACTIVE
     */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
