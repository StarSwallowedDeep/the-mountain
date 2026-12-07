package com.themountain.api.dto.hr;

import com.themountain.api.entity.SnapHeadcount;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** SnapHeadcount 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class SnapHeadcountResponse {
    private Long snapshotId;
    private LocalDate snapshotDate;
    private Long orgId;
    private String orgName;
    private Long positionId;
    private String positionName;
    private Long jobId;
    private String jobName;
    private Integer headcount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SnapHeadcountResponse from(SnapHeadcount entity) {
        SnapHeadcountResponse response = new SnapHeadcountResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
