package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.DimCampaign;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DimCampaign 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCampaignRequest {
    @NotBlank(message = "campaignName은(는) 필수입니다.")
    private String campaignName;

    @NotBlank(message = "campaignType은(는) 필수입니다.")
    private String campaignType;

    @NotNull(message = "startDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate startDate;

    @NotNull(message = "endDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate endDate;

    private BigDecimal budget;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "종료일은 시작일보다 빠를 수 없습니다.")
    public boolean isEndDateNotBeforeStart() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public DimCampaign toEntity() {
        DimCampaign entity = new DimCampaign();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
