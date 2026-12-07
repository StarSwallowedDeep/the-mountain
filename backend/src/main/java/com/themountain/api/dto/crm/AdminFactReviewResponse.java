package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactReview;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactReview 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class AdminFactReviewResponse {
    private Long reviewId;
    private String customerId;
    private String productId;
    private Integer rating;
    private String content;
    private LocalDate createdDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdminFactReviewResponse from(FactReview entity) {
        AdminFactReviewResponse response = new AdminFactReviewResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
