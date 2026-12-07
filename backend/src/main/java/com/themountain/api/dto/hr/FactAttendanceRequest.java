package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactAttendance;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactAttendance 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactAttendanceRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotNull(message = "workDate은(는) 필수입니다.")
    @DateRange private LocalDate workDate;

    @DateRange private LocalDateTime checkIn;

    @DateRange private LocalDateTime checkOut;

    @NotBlank(message = "status은(는) 필수입니다.")
    private String status;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @AssertTrue(message = "퇴근 시각은 출근 시각보다 빠를 수 없습니다.")
    public boolean isCheckOutNotBeforeCheckIn() {
        return checkIn == null || checkOut == null || !checkOut.isBefore(checkIn);
    }

    public FactAttendance toEntity() {
        FactAttendance entity = new FactAttendance();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
