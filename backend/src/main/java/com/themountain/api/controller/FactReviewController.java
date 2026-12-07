package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactReviewResponse;
import com.themountain.api.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-review")
@RequiredArgsConstructor
public class FactReviewController {
    private final ReviewService service;
    @GetMapping public Page<FactReviewResponse> list(Pageable pageable) { return service.listAllReviews(pageable); }
    @GetMapping("/{id}") public ResponseEntity<FactReviewResponse> get(@PathVariable Long id) {
        return service.getReview(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
