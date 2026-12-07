package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactMarketingCost;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactMarketingCost 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactMarketingCostResponse {
    private Long costId;
    private String yearMonth;
    private Long campaignId;
    private String campaignName;
    private String costType;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactMarketingCostResponse from(FactMarketingCost entity) {
        FactMarketingCostResponse response = new FactMarketingCostResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
