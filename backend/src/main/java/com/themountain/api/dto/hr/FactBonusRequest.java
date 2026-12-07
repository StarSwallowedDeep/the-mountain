package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactBonus;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactBonus 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactBonusRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotBlank(message = "bonusType은(는) 필수입니다.")
    private String bonusType;

    @NotNull(message = "amount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "amount은(는) 0 이상이어야 합니다.")
    private BigDecimal amount;

    @NotNull(message = "paidDate은(는) 필수입니다.")
    @DateRange private LocalDate paidDate;

    public FactBonus toEntity() {
        FactBonus entity = new FactBonus();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
