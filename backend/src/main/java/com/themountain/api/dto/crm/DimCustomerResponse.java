package com.themountain.api.dto.crm;

import com.themountain.api.entity.DimCustomer;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DimCustomer 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimCustomerResponse {
    private String customerId;
    private String name;
    /** 로그인 이메일(개인정보). 어드민 고객 화면 전용이며 서비스가 채운다. */
    private String email;
    private LocalDate joinDate;
    private String gender;
    private LocalDate birthDate;
    private String grade;
    private String zipcode;
    private String address;
    private String withdrawalCd;
    private LocalDateTime withdrawalDt;
    private LocalDateTime lastVisitDt;
    private String dormancyYn;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCustomerResponse from(DimCustomer entity) {
        DimCustomerResponse response = new DimCustomerResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
