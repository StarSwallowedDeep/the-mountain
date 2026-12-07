package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactAdPerformance;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactAdPerformance 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactAdPerformanceRequest {
    @NotNull(message = "campaignId은(는) 필수입니다.")
    private Long campaignId;

    @NotNull(message = "adDate은(는) 필수입니다.")
    @DateRange private LocalDate adDate;

    @NotNull(message = "impressions은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "impressions은(는) 0 이상이어야 합니다.")
    private Integer impressions;

    @NotNull(message = "clicks은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "clicks은(는) 0 이상이어야 합니다.")
    private Integer clicks;

    @NotNull(message = "conversions은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "conversions은(는) 0 이상이어야 합니다.")
    private Integer conversions;

    @NotNull(message = "spend은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "spend은(는) 0 이상이어야 합니다.")
    private BigDecimal spend;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "클릭 수는 노출 수를 넘을 수 없습니다.")
    public boolean isClicksWithinImpressions() {
        return impressions == null || clicks == null || clicks <= impressions;
    }

    public FactAdPerformance toEntity() {
        FactAdPerformance entity = new FactAdPerformance();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
