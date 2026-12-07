package com.themountain.api.dto.crm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactMarketingCost;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import com.themountain.api.dto.ValidationPatterns;
import lombok.Data;
import java.math.BigDecimal;

/** FactMarketingCost 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactMarketingCostRequest {
    @NotBlank(message = "yearMonth은(는) 필수입니다.")
    @Pattern(regexp = ValidationPatterns.YEAR_MONTH, message = "연월은 YYYY-MM 형식이어야 합니다.")
    private String yearMonth;

    @NotNull(message = "캠페인을 선택해 주세요.")
    private Long campaignId;

    @NotBlank(message = "costType은(는) 필수입니다.")
    private String costType;

    @NotNull(message = "amount은(는) 필수입니다.")
    @PositiveOrZero(message = "비용 금액은 0 이상이어야 합니다.")
    private BigDecimal amount;

    public FactMarketingCost toEntity() {
        FactMarketingCost entity = new FactMarketingCost();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
