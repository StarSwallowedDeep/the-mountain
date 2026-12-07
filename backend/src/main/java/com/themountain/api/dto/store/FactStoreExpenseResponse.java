package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreExpense;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** FactStoreExpense 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactStoreExpenseResponse {
    private Long expenseId;
    private Long storeId;
    private String storeName;
    private String yearMonth;
    private String expenseType;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStoreExpenseResponse from(FactStoreExpense entity) {
        FactStoreExpenseResponse response = new FactStoreExpenseResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
