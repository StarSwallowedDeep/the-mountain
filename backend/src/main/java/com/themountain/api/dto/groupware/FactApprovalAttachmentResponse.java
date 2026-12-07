package com.themountain.api.dto.groupware;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactApprovalAttachment;
import lombok.Data;

@Data
public class FactApprovalAttachmentResponse {
    private Long attachId;
    private Long approvalId;
    private String originalName;
    private Long fileSize;
    private String contentType;

    public static FactApprovalAttachmentResponse from(FactApprovalAttachment entity) {
        FactApprovalAttachmentResponse response = new FactApprovalAttachmentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
