package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.service.support.MasterCrudSupport;

import com.themountain.api.dto.review.ReviewRequest;
import com.themountain.api.dto.crm.AdminFactReviewResponse;
import com.themountain.api.dto.crm.FactReviewResponse;
import com.themountain.api.dto.review.ReviewResponse;
import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.FactCustomerActivity;
import com.themountain.api.entity.FactReview;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.FactCustomerActivityRepository;
import com.themountain.api.repository.FactReviewRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final FactReviewRepository reviewRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactCustomerActivityRepository activityRepository;
    private final DimCustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<FactReviewResponse> listAllReviews(Pageable pageable) {
        return reviewRepository.findAll(pageable).map(FactReviewResponse::from);
    }

    @Transactional(readOnly = true)
    public Optional<FactReviewResponse> getReview(Long id) {
        return reviewRepository.findById(id).map(FactReviewResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<AdminFactReviewResponse> listAdminReviews(Pageable pageable) {
        return reviewRepository.findAll(pageable).map(AdminFactReviewResponse::from);
    }

    @Transactional
    public boolean deleteAdminReview(Long id) {
        return MasterCrudSupport.delete(reviewRepository, id);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(String productId) {

        List<FactReview> reviews =
                reviewRepository.findByProductIdOrderByCreatedDateDesc(productId);

        return toResponses(reviews);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(String customerId) {

        List<FactReview> reviews =
                reviewRepository.findByCustomerIdOrderByCreatedDateDesc(customerId);

        return toResponses(reviews);
    }

    @Transactional
    public ReviewResponse writeReview(
            String customerId,
            ReviewRequest req
    ) {

        // 구매 인증: 배송완료 또는 구매확정된 주문이어야 함
        if (!orderItemRepository.existsPurchaseCompleted(
                customerId,
                req.getProductId()
        )) {
            throw BusinessRuleException.badRequest(
                    "배송완료된 구매 이력이 있는 상품만 리뷰를 작성할 수 있습니다."
            );
        }

        // 중복 리뷰 방지
        if (reviewRepository.existsByCustomerIdAndProductId(
                customerId,
                req.getProductId()
        )) {
            throw BusinessRuleException.badRequest(
                    "이미 리뷰를 작성하셨습니다."
            );
        }

        FactReview review = new FactReview();

        review.setCustomerId(customerId);
        review.setProductId(req.getProductId());
        review.setRating(req.getRating());
        review.setContent(req.getContent());
        review.setCreatedDate(LocalDate.now());
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());

        FactReview savedReview = reviewRepository.save(review);

        // 고객 활동 기록
        FactCustomerActivity activity = new FactCustomerActivity();

        activity.setCustomerId(customerId);
        activity.setActivityType("리뷰작성");
        activity.setActivityDate(LocalDateTime.now());
        activity.setCreatedAt(LocalDateTime.now());
        activity.setUpdatedAt(LocalDateTime.now());

        activityRepository.save(activity);

        return toResponse(savedReview);
    }

    @Transactional
    public void deleteReview(String customerId, Long reviewId) {

        FactReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "리뷰를 찾을 수 없습니다."
                ));

        if (!review.getCustomerId().equals(customerId)) {
            throw BusinessRuleException.badRequest(
                    "본인의 리뷰만 삭제할 수 있습니다."
            );
        }

        reviewRepository.delete(review);
    }

    /**
     * 여러 리뷰의 작성자 이름을 한 번에 조회하고 마스킹한다.
     */
    private List<ReviewResponse> toResponses(List<FactReview> reviews) {

        if (reviews == null || reviews.isEmpty()) {
            return List.of();
        }

        // 리뷰 작성자 ID 목록
        List<String> customerIds = reviews.stream()
                .map(FactReview::getCustomerId)
                .filter(id -> id != null && !id.isBlank())
                .distinct()
                .collect(Collectors.toList());

        // 회원 이름 조회 및 마스킹
        Map<String, String> maskedNames =
                customerRepository.findAllById(customerIds)
                        .stream()
                        .collect(Collectors.toMap(
                                DimCustomer::getCustomerId,
                                customer -> maskName(customer.getName())
                        ));

        return reviews.stream()
                .map(review -> ReviewResponse.from(
                        review,
                        maskedNames.getOrDefault(
                                review.getCustomerId(),
                                "고객"
                        )
                ))
                .collect(Collectors.toList());
    }

    /**
     * 리뷰 작성자 이름 마스킹
     *
     * awef       -> a***
     * mountain   -> m*******
     * 홍길동      -> 홍**
     */
    private String maskName(String name) {

        if (name == null || name.isBlank()) {
            return "고객";
        }

        String trimmedName = name.trim();

        int firstCharacterLength =
                Character.charCount(trimmedName.codePointAt(0));

        return trimmedName.substring(0, firstCharacterLength) + "***";
    }

    /**
     * 리뷰 작성 직후 응답 생성
     */
    private ReviewResponse toResponse(FactReview review) {

        String authorName = customerRepository
                .findById(review.getCustomerId())
                .map(DimCustomer::getName)
                .map(this::maskName)
                .orElse("고객");

        return ReviewResponse.from(review, authorName);
    }
}
