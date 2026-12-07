package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCsInquiry;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactCsInquiry 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class AdminFactCsInquiryResponse {
    private Long inquiryId;
    private String customerId;
    private Long orderItemId;
    private String inquiryType;
    private String title;
    private String content;
    private String reply;
    private LocalDateTime repliedAt;
    private String status;
    private LocalDate createdDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdminFactCsInquiryResponse from(FactCsInquiry entity) {
        AdminFactCsInquiryResponse response = new AdminFactCsInquiryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
