package com.themountain.api.dto.crm;

import com.themountain.api.entity.DimCampaign;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DimCampaign 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimCampaignResponse {
    private Long campaignId;
    private String campaignName;
    private String campaignType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal budget;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCampaignResponse from(DimCampaign entity) {
        DimCampaignResponse response = new DimCampaignResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
