package com.themountain.api.dto.history;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.HistProductPrice;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistProductPrice 조회 응답. 기존 JSON 필드명과 타입을 유지한다. */
@Data
public class HistProductPriceResponse {
    private Long priceHistId;
    private String productId;
    private String productName;
    private Long policyId;
    private String policyName;
    private BigDecimal price;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistProductPriceResponse from(HistProductPrice entity) {
        HistProductPriceResponse response = new HistProductPriceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
