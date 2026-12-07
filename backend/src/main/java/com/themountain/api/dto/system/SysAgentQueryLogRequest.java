package com.themountain.api.dto.system;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.SysAgentQueryLog;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** SysAgentQueryLog 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SysAgentQueryLogRequest {
    @NotBlank(message = "질의한 직원은 필수입니다.")
    @Size(max = 255, message = "직원 ID는 255자 이하여야 합니다.")
    private String employeeId;
    @NotBlank(message = "질의 내용은 필수입니다.")
    private String queryText;
    private String responseText;
    @NotNull(message = "질의 일시는 필수입니다.")
    private LocalDateTime queryDate;
    public SysAgentQueryLog toEntity() {
        SysAgentQueryLog entity = new SysAgentQueryLog();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
