package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactAccountsReceivable;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactAccountsReceivable 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactAccountsReceivableResponse {
    private Long arId;
    private String channelId;
    private String channelName;
    private String yearMonth;
    private BigDecimal amount;
    private BigDecimal collectedAmount;
    private String status;
    private LocalDate collectedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactAccountsReceivableResponse from(FactAccountsReceivable entity) {
        FactAccountsReceivableResponse response = new FactAccountsReceivableResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
