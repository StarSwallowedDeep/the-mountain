package com.themountain.api.dto.groupware;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactApproval;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 결재 문서 상세 응답: 문서 + 결재선 + 첨부 + 로그인 직원 기준 가능 동작. */
@Data
public class FactApprovalDetailResponse {
    private Long approvalId;
    private String docNo;
    private String title;
    private String content;
    private String requesterId;
    private String requesterName;
    private Long orgId;
    private String orgName;
    private String approvalType;
    private String status;
    private LocalDateTime requestedDate;
    private LocalDateTime completedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<FactApprovalLineResponse> lines = new ArrayList<>();
    private List<FactApprovalAttachmentResponse> attachments = new ArrayList<>();
    private boolean canEdit;          // 기안 상태 + 기안자: 수정·삭제·상신·첨부 추가/삭제
    private boolean canCancel;        // 상신 상태 + 기안자 + 아직 아무도 처리하지 않음
    private Long myActionLineId;      // 지금 로그인 직원이 승인/반려할 수 있는 결재선(없으면 null)

    public static FactApprovalDetailResponse from(FactApproval entity) {
        FactApprovalDetailResponse response = new FactApprovalDetailResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
