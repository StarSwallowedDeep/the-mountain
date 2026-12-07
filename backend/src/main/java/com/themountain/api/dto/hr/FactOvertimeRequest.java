package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactOvertime;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactOvertime 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactOvertimeRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotNull(message = "workDate은(는) 필수입니다.")
    @DateRange private LocalDate workDate;

    @NotNull(message = "hours은(는) 필수입니다.")
    private BigDecimal hours;

    public FactOvertime toEntity() {
        FactOvertime entity = new FactOvertime();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
