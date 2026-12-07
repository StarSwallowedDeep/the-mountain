package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimPricePolicy;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimPricePolicyResponse {
    private Long policyId;
    private String policyName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimPricePolicyResponse from(DimPricePolicy entity) {
        DimPricePolicyResponse response = new DimPricePolicyResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
