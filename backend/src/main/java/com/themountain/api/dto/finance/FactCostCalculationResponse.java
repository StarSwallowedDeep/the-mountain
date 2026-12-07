package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactCostCalculation;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactCostCalculation 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactCostCalculationResponse {
    private Long costId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private Long categoryId;
    private String categoryName;
    private BigDecimal materialCost;
    private BigDecimal subMaterialCost;
    private BigDecimal laborCost;
    private BigDecimal logisticsCost;
    private BigDecimal totalCost;
    private LocalDate costDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCostCalculationResponse from(FactCostCalculation entity) {
        FactCostCalculationResponse response = new FactCostCalculationResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
