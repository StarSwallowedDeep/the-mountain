package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactSettlement;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactSettlement 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactSettlementResponse {
    private Long settlementId;
    private String channelId;
    private String channelName;
    private String yearMonth;
    private BigDecimal grossSales;
    private BigDecimal commissionAmount;
    private BigDecimal netSettlement;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactSettlementResponse from(FactSettlement entity) {
        FactSettlementResponse response = new FactSettlementResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
