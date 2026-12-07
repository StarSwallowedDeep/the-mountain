package com.themountain.api.dto.report;

import com.themountain.api.entity.MartBudgetActual;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartBudgetActual 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartBudgetActualResponse {
    private Long budgetActualId;
    private Integer fiscalYear;
    private Long orgId;
    private String orgName;
    private String accountId;
    private String accountName;
    private BigDecimal actualAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartBudgetActualResponse from(MartBudgetActual entity) {
        MartBudgetActualResponse response = new MartBudgetActualResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
