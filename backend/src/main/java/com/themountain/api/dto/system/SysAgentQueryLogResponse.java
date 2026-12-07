package com.themountain.api.dto.system;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.SysAgentQueryLog;
import lombok.Data;
import java.time.LocalDateTime;

/** SysAgentQueryLog 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class SysAgentQueryLogResponse {
    private Long queryId;
    private String employeeId;
    private String employeeName;
    private String queryText;
    private String responseText;
    private LocalDateTime queryDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SysAgentQueryLogResponse from(SysAgentQueryLog entity) {
        SysAgentQueryLogResponse response = new SysAgentQueryLogResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
