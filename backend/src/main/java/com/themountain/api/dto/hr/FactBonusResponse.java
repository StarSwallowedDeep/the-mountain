package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactBonus;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactBonus 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactBonusResponse {
    private Long bonusId;
    private String employeeId;
    private String employeeName;
    private String bonusType;
    private BigDecimal amount;
    private LocalDate paidDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactBonusResponse from(FactBonus entity) {
        FactBonusResponse response = new FactBonusResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
