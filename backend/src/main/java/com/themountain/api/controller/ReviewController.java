package com.themountain.api.controller;


import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.review.ReviewRequest;
import com.themountain.api.dto.review.ReviewResponse;
import com.themountain.api.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping
    public List<ReviewResponse> getProductReviews(@RequestParam String productId) {
        return reviewService.getProductReviews(productId);
    }

    @GetMapping("/my")
    public List<ReviewResponse> getMyReviews(@RequestHeader("Authorization") String authHeader) {
        return reviewService.getMyReviews(jwtAuthHelper.requireCustomerId(authHeader));
    }

    @PostMapping
    public ReviewResponse writeReview(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ReviewRequest req) {
        return reviewService.writeReview(jwtAuthHelper.requireCustomerId(authHeader), req);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long reviewId) {
        reviewService.deleteReview(jwtAuthHelper.requireCustomerId(authHeader), reviewId);
        return ResponseEntity.noContent().build();
    }
}
