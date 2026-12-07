package com.themountain.api.dto.review;

import com.themountain.api.entity.FactReview;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ReviewResponse {

    private Long reviewId;
    private String customerId;

    // 실제 회원 이름을 마스킹한 리뷰 작성자 표시명
    private String authorName;

    private String productId;
    private Integer rating;
    private String content;
    private LocalDate createdDate;

    public static ReviewResponse from(FactReview review) {
        return from(review, "고객");
    }

    public static ReviewResponse from(
            FactReview review,
            String authorName
    ) {
        return ReviewResponse.builder()
                .reviewId(review.getReviewId())
                .customerId(review.getCustomerId())
                .authorName(authorName)
                .productId(review.getProductId())
                .rating(review.getRating())
                .content(review.getContent())
                .createdDate(review.getCreatedDate())
                .build();
    }
}
