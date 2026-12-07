package com.themountain.api.dto.groupware;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactSchedule;
import com.themountain.api.dto.DtoEntityMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;

/** FactSchedule 등록 요청 DTO. DB 생성 PK는 요청에서 받지 않는다. 기존 업무 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactScheduleRequest {
    @NotBlank(message = "title은(는) 필수입니다.")
    @Size(max = 200, message = "title은 200자 이하여야 합니다.")
    private String title;
    @NotBlank(message = "scheduleType은(는) 필수입니다.")
    @Size(max = 50, message = "scheduleType은 50자 이하여야 합니다.")
    private String scheduleType;
    @NotNull(message = "startDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate startDate;
    @NotNull(message = "endDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate endDate;
    // 시간은 선택이다(비워 두면 종일 일정)
    private LocalTime startTime;
    private LocalTime endTime;
    // 직원(employeeId)은 요청으로 받지 않는다. 서버가 로그인한 직원으로 채운다.
    @Size(max = 1000, message = "description은 1000자 이하여야 합니다.")
    private String description;
    public FactSchedule toEntity() {
        FactSchedule entity = new FactSchedule();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
