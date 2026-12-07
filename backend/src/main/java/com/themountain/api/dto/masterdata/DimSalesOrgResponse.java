package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimSalesOrg;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimSalesOrgResponse {
    private Long salesOrgId;
    private Long orgId;
    private String orgName;
    private String managerEmployeeId;
    private String managerEmployeeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimSalesOrgResponse from(DimSalesOrg entity) {
        DimSalesOrgResponse response = new DimSalesOrgResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
