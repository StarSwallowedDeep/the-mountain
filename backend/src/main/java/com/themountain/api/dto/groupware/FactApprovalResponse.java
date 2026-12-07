package com.themountain.api.dto.groupware;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactApproval;
import lombok.Data;
import java.time.LocalDateTime;

/** 결재 문서 목록 응답(내용·결재선 제외). 현재 결재 단계/결재자 요약 포함. */
@Data
public class FactApprovalResponse {
    private Long approvalId;
    private String docNo;
    private String title;
    private String requesterId;
    private String requesterName;
    private Long orgId;
    private String orgName;
    private String approvalType;
    private String status;
    private LocalDateTime requestedDate;
    private LocalDateTime completedDate;
    private Integer totalSteps;
    private Integer currentStep;          // 상신 상태일 때만 (지금 결재할 단계)
    private String currentApproverId;
    private String currentApproverName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactApprovalResponse from(FactApproval entity) {
        FactApprovalResponse response = new FactApprovalResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
