package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimCostCenter;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimCostCenterResponse {
    private String costCenterId;
    private String costCenterName;
    private Long orgId;
    private String orgName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCostCenterResponse from(DimCostCenter entity) {
        DimCostCenterResponse response = new DimCostCenterResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
