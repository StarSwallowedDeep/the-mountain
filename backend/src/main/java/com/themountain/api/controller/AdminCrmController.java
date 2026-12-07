package com.themountain.api.controller;

import com.themountain.api.dto.crm.AdminFactCsInquiryResponse;
import com.themountain.api.dto.crm.AdminFactReviewResponse;
import com.themountain.api.dto.inquiry.ReplyRequest;
import com.themountain.api.service.CsInquiryService;
import com.themountain.api.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 어드민 전용 고객·CRM API. 문의/리뷰 업무 로직은 각 도메인 서비스에 위임한다. */
@RestController
@RequestMapping("/api/admin/crm")
@RequiredArgsConstructor
public class AdminCrmController {
    private final CsInquiryService inquiryService;
    private final ReviewService reviewService;

    @GetMapping("/inquiries")
    public Page<AdminFactCsInquiryResponse> listInquiries(Pageable pageable) {
        return inquiryService.listAdminInquiries(pageable);
    }

    @PutMapping("/inquiries/{inquiryId}/reply")
    public ResponseEntity<AdminFactCsInquiryResponse> replyInquiry(
            @PathVariable Long inquiryId,
            @Valid @RequestBody ReplyRequest request) {
        return inquiryService.replyAdminInquiry(inquiryId, request.getReply())
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/inquiries/{inquiryId}")
    public ResponseEntity<Void> deleteInquiry(@PathVariable Long inquiryId) {
        if (!inquiryService.deleteAdminInquiry(inquiryId)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reviews")
    public Page<AdminFactReviewResponse> listReviews(Pageable pageable) {
        return reviewService.listAdminReviews(pageable);
    }

    // 어드민 리뷰 수정은 제거했다(고객 리뷰 내용을 운영자가 바꾸지 않음). 삭제만 남긴다.
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        if (!reviewService.deleteAdminReview(reviewId)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
