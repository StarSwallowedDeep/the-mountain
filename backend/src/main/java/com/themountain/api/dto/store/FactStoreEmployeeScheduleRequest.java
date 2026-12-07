package com.themountain.api.dto.store;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactStoreEmployeeSchedule;
import com.themountain.api.dto.DtoEntityMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;

/** FactStoreEmployeeSchedule 등록 요청 DTO. DB 생성 PK는 요청에서 받지 않는다. 기존 업무 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStoreEmployeeScheduleRequest {
    @NotNull(message = "storeId은(는) 필수입니다.")
    private Long storeId;
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;
    @NotNull(message = "workDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 365) private LocalDate workDate;
    @NotBlank(message = "shift은(는) 필수입니다.")
    private String shift;
    public FactStoreEmployeeSchedule toEntity() {
        FactStoreEmployeeSchedule entity = new FactStoreEmployeeSchedule();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
