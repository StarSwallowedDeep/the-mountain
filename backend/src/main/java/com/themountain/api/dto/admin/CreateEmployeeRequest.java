package com.themountain.api.dto.admin;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateEmployeeRequest {

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
    private String password;

    @NotBlank(message = "이름은 필수입니다.")
    private String name;

    // 직원 생년월일
    @Past(message = "생년월일은 과거 날짜여야 합니다.")
    @DateRange private LocalDate birthDate;

    // 성별: M 또는 F
    @Pattern(
        regexp = "M|F",
        message = "성별은 M 또는 F만 입력할 수 있습니다."
    )
    private String gender;

    @NotNull(message = "직급은 필수입니다.")
    private Long positionId;

    private Long jobId;

    private Long orgId;

    // SUPER_ADMIN / MANAGER / STAFF
    private String role;

    // 출근 기준 시간 (예: 09:00)
    private LocalTime checkInStandard;
}
