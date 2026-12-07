package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCampaignResponse;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactCampaignResponse 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCampaignResponseResponse {
    private Long responseId;
    private Long campaignId;
    private String campaignName;
    private String customerId;
    private String responseType;
    private LocalDateTime responseDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCampaignResponseResponse from(FactCampaignResponse entity) {
        FactCampaignResponseResponse response = new FactCampaignResponseResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
