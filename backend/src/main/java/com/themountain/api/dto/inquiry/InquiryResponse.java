package com.themountain.api.dto.inquiry;

import com.themountain.api.entity.FactCsInquiry;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class InquiryResponse {

    private Long inquiryId;
    private String inquiryType;
    private String title;
    private String content;
    private String status;
    private String reply;
    private LocalDateTime repliedAt;
    private LocalDate createdDate;

    public static InquiryResponse from(FactCsInquiry e) {
        return InquiryResponse.builder()
                .inquiryId(e.getInquiryId())
                .inquiryType(e.getInquiryType())
                .title(e.getTitle())
                .content(e.getContent())
                .status(e.getStatus())
                .reply(e.getReply())
                .repliedAt(e.getRepliedAt())
                .createdDate(e.getCreatedDate())
                .build();
    }
}
