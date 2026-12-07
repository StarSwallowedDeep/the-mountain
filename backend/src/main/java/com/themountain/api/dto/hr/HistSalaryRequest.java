package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.HistSalary;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** HistSalary 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistSalaryRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotNull(message = "effectiveDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 365) private LocalDate effectiveDate;

    @NotNull(message = "annualSalary은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "annualSalary은(는) 0 이상이어야 합니다.")
    private BigDecimal annualSalary;

    @NotBlank(message = "salaryType은(는) 필수입니다.")
    private String salaryType;

    private BigDecimal increaseRate;

    public HistSalary toEntity() {
        HistSalary entity = new HistSalary();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
