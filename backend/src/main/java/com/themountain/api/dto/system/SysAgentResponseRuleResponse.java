package com.themountain.api.dto.system;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.SysAgentResponseRule;
import lombok.Data;
import java.time.LocalDateTime;

/** SysAgentResponseRule 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class SysAgentResponseRuleResponse {
    private String ruleId;
    private String questionPattern;
    private String verifiedSql;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SysAgentResponseRuleResponse from(SysAgentResponseRule entity) {
        SysAgentResponseRuleResponse response = new SysAgentResponseRuleResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
