package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactCampaignResponse;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/** FactCampaignResponse 일괄 등록 요청 DTO. 고객 한 명당 행 하나가 만들어진다. PK는 서버/DB가 관리한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactCampaignResponseRequest {
    @NotNull(message = "campaignId은(는) 필수입니다.")
    private Long campaignId;

    @NotEmpty(message = "고객을 한 명 이상 선택해 주세요.")
    @Size(max = 500, message = "한 번에 최대 500명까지 등록할 수 있습니다.")
    private List<String> customerIds;

    @NotBlank(message = "responseType은(는) 필수입니다.")
    private String responseType;

    @NotNull(message = "responseDate은(는) 필수입니다.")
    @DateRange private LocalDateTime responseDate;

    public FactCampaignResponse toEntity(String customerId) {
        FactCampaignResponse entity = new FactCampaignResponse();
        entity.setCampaignId(campaignId);
        entity.setCustomerId(customerId);
        entity.setResponseType(responseType);
        entity.setResponseDate(responseDate);
        return entity;
    }
}
