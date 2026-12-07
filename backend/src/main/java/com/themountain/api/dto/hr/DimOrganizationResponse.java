package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimOrganization;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** DimOrganization 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimOrganizationResponse {
    private Long orgId;
    private String orgName;
    private Long parentOrgId;
    private String parentOrgName;
    private String orgLevel;
    private String orgType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimOrganizationResponse from(DimOrganization entity) {
        DimOrganizationResponse response = new DimOrganizationResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
