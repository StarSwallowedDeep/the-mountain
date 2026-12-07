package com.themountain.api.dto.groupware;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactApprovalLine;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FactApprovalLineResponse {
    private Long lineId;
    private Long approvalId;
    private Integer stepNo;
    private String approverId;
    private String approverName;
    private String status;
    private LocalDateTime actedAt;
    private String comment;

    public static FactApprovalLineResponse from(FactApprovalLine entity) {
        FactApprovalLineResponse response = new FactApprovalLineResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
