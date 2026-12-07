package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactSalesPlan;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactSalesPlan 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactSalesPlanResponse {
    private Long planId;
    private Integer fiscalYear;
    private Integer month;
    private String channelId;
    private String channelName;
    private Long salesOrgId;
    private String salesOrgName;
    private BigDecimal targetAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactSalesPlanResponse from(FactSalesPlan entity) {
        FactSalesPlanResponse response = new FactSalesPlanResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
