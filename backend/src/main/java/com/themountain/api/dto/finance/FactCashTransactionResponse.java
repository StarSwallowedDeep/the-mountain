package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactCashTransaction;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactCashTransaction 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactCashTransactionResponse {
    private Long cashTxnId;
    private LocalDate txnDate;
    private String txnType;
    private String accountId;
    private String accountName;
    private Long orgId;
    private String orgName;
    private BigDecimal amount;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCashTransactionResponse from(FactCashTransaction entity) {
        FactCashTransactionResponse response = new FactCashTransactionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
