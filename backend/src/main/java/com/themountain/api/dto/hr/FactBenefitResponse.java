package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactBenefit;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactBenefit 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactBenefitResponse {
    private Long benefitId;
    private String employeeId;
    private String employeeName;
    private String benefitType;
    private BigDecimal amount;
    private LocalDate usedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactBenefitResponse from(FactBenefit entity) {
        FactBenefitResponse response = new FactBenefitResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
