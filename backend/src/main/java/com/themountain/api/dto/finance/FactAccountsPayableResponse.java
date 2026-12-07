package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactAccountsPayable;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactAccountsPayable 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactAccountsPayableResponse {
    private Long apId;
    private Long supplierId;
    private String supplierName;
    private String invoiceId;
    private BigDecimal amount;
    private LocalDate dueDate;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactAccountsPayableResponse from(FactAccountsPayable entity) {
        FactAccountsPayableResponse response = new FactAccountsPayableResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
