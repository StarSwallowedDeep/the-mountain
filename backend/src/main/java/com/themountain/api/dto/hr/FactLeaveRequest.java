package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactLeave;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactLeave 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactLeaveRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotBlank(message = "leaveType은(는) 필수입니다.")
    private String leaveType;

    @NotNull(message = "startDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 365) private LocalDate startDate;

    @NotNull(message = "endDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 365) private LocalDate endDate;

    @NotNull(message = "days은(는) 필수입니다.")
    private BigDecimal days;

    public FactLeave toEntity() {
        FactLeave entity = new FactLeave();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
