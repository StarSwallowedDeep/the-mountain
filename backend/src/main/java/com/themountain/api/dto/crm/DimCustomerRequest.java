package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DimCustomer 수정 요청 DTO(등록은 쇼핑몰 회원가입). PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCustomerRequest {
    @NotBlank(message = "name은(는) 필수입니다.")
    private String name;

    @NotNull(message = "joinDate은(는) 필수입니다.")
    @DateRange private LocalDate joinDate;

    private String gender;

    @PastOrPresent(message = "생년월일은 오늘 이후일 수 없습니다.")
    @DateRange private LocalDate birthDate;

    private String grade;

    private String zipcode;

    private String address;

    private String withdrawalCd;

    @DateRange private LocalDateTime withdrawalDt;

    @DateRange private LocalDateTime lastVisitDt;

    private String dormancyYn;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @AssertTrue(message = "생년월일은 가입일보다 이전이어야 합니다.")
    public boolean isBirthDateBeforeJoinDate() {
        return birthDate == null || joinDate == null || birthDate.isBefore(joinDate);
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    @AssertTrue(message = "탈퇴일시·최근 방문일시는 가입일 이후여야 합니다.")
    public boolean isActivityNotBeforeJoinDate() {
        if (joinDate == null) return true;
        return (withdrawalDt == null || !withdrawalDt.toLocalDate().isBefore(joinDate))
                && (lastVisitDt == null || !lastVisitDt.toLocalDate().isBefore(joinDate));
    }
}
