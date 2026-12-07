package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactExpense;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactExpense 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactExpenseResponse {
    private Long expenseId;
    private String costCenterId;
    private String costCenterName;
    private Long orgId;
    private String orgName;
    private String accountId;
    private String accountName;
    private LocalDate expenseDate;
    private BigDecimal amount;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactExpenseResponse from(FactExpense entity) {
        FactExpenseResponse response = new FactExpenseResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
