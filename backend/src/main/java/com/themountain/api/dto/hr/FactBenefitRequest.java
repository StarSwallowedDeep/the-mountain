package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactBenefit;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactBenefit 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactBenefitRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotBlank(message = "benefitType은(는) 필수입니다.")
    private String benefitType;

    @NotNull(message = "금액은 필수입니다.")
    @Positive(message = "금액은 0보다 커야 합니다.")
    private BigDecimal amount;

    @NotNull(message = "usedDate은(는) 필수입니다.")
    @DateRange private LocalDate usedDate;

    public FactBenefit toEntity() {
        FactBenefit entity = new FactBenefit();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
