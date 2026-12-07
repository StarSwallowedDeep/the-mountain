package com.themountain.api.dto.report;

import com.themountain.api.entity.MartBudgetVsActual;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartBudgetVsActual 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartBudgetVsActualResponse {
    private Long budgetId;
    private Integer fiscalYear;
    private String category;
    private BigDecimal plannedAmount;
    private BigDecimal actualAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartBudgetVsActualResponse from(MartBudgetVsActual entity) {
        MartBudgetVsActualResponse response = new MartBudgetVsActualResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
