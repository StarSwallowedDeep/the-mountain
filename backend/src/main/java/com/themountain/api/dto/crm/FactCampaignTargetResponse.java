package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCampaignTarget;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactCampaignTarget 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCampaignTargetResponse {
    private Long targetId;
    private Long campaignId;
    private String campaignName;
    private String customerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCampaignTargetResponse from(FactCampaignTarget entity) {
        FactCampaignTargetResponse response = new FactCampaignTargetResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
