package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactBudget;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactBudget 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactBudgetResponse {
    private Long budgetId;
    private Integer fiscalYear;
    private Long orgId;
    private String orgName;
    private String accountId;
    private String accountName;
    private BigDecimal budgetAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactBudgetResponse from(FactBudget entity) {
        FactBudgetResponse response = new FactBudgetResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
