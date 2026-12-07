package com.themountain.api.dto.system;

import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.SysAgentResponseRule;
import lombok.Data;

/** SysAgentResponseRule 등록 요청. ruleId는 서버가 발급하므로 받지 않는다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SysAgentResponseRuleRequest {
    @NotBlank(message = "questionPattern은(는) 필수입니다.")
    private String questionPattern;
    @NotBlank(message = "verifiedSql은(는) 필수입니다.")
    private String verifiedSql;
    private String category;
    public SysAgentResponseRule toEntity() {
        SysAgentResponseRule entity = new SysAgentResponseRule();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
