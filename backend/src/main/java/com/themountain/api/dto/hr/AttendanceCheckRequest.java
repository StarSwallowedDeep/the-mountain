package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttendanceCheckRequest {
    @NotBlank(message = "직원 ID가 필요합니다.")
    private String employeeId;
}
