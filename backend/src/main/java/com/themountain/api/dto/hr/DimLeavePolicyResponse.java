package com.themountain.api.dto.hr;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimLeavePolicy;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DimLeavePolicyResponse {
    private Long policyId;
    private Integer minYears;
    private Integer maxYears;
    private BigDecimal grantDays;
    private String accrualType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimLeavePolicyResponse from(DimLeavePolicy entity) {
        DimLeavePolicyResponse response = new DimLeavePolicyResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}