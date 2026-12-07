package com.themountain.api.dto.report;

import com.themountain.api.entity.MartProfitLoss;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartProfitLoss 조회 응답 DTO. orgId 가 null 인 행은 전사 합계다. */
@Data
public class MartProfitLossResponse {
    private Long plId;
    private String yearMonth;
    private Long orgId;
    private String orgName;
    private BigDecimal revenue;
    private BigDecimal cogs;
    private BigDecimal sga;
    private BigDecimal operatingProfit;
    private BigDecimal nonOperatingIncome;
    private BigDecimal nonOperatingExpense;
    private BigDecimal incomeTax;
    private BigDecimal netIncome;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartProfitLossResponse from(MartProfitLoss entity) {
        MartProfitLossResponse response = new MartProfitLossResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        if (entity.getOrgId() == null) response.setOrgName("전사 합계");
        return response;
    }
}
