package com.themountain.api.controller;

import com.themountain.api.dto.promotion.DimPromotionProductRequest;
import com.themountain.api.dto.promotion.DimPromotionProductResponse;
import com.themountain.api.dto.promotion.DimPromotionRequest;
import com.themountain.api.dto.promotion.DimPromotionResponse;
import com.themountain.api.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 상품 할인 프로모션 관리 API.
 *
 * 기본 경로: /api/promotions
 * 상품은 SKU가 아닌 상품 마스터 ID 기준으로 관리한다.
 */
@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    /** 전체 프로모션 목록 조회 */
    @GetMapping
    public ResponseEntity<List<DimPromotionResponse>> getPromotions() {
        return ResponseEntity.ok(
                promotionService.getPromotions()
        );
    }

    /** 어드민 목록 화면용 페이지 조회(검색어·기간·정렬·페이지 크기 지원) */
    @GetMapping("/page")
    public ResponseEntity<Page<DimPromotionResponse>> getPromotionPage(Pageable pageable) {
        return ResponseEntity.ok(promotionService.getPromotionPage(pageable));
    }

    /** 프로모션 상세 조회 */
    @GetMapping("/{promotionId}")
    public ResponseEntity<DimPromotionResponse> getPromotion(
            @PathVariable Long promotionId
    ) {
        return ResponseEntity.ok(
                promotionService.getPromotion(promotionId)
        );
    }

    /** 프로모션 등록 */
    @PostMapping
    public ResponseEntity<DimPromotionResponse> createPromotion(
            @Valid @RequestBody DimPromotionRequest request
    ) {
        DimPromotionResponse response =
                promotionService.createPromotion(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    /** 프로모션 수정 */
    @PutMapping("/{promotionId}")
    public ResponseEntity<DimPromotionResponse> updatePromotion(
            @PathVariable Long promotionId,
            @Valid @RequestBody DimPromotionRequest request
    ) {
        return ResponseEntity.ok(
                promotionService.updatePromotion(promotionId, request)
        );
    }

    /** 프로모션 삭제 */
    @DeleteMapping("/{promotionId}")
    public ResponseEntity<Void> deletePromotion(
            @PathVariable Long promotionId
    ) {
        promotionService.deletePromotion(promotionId);
        return ResponseEntity.noContent().build();
    }

    /** 프로모션 대상 상품 목록 조회 */
    @GetMapping("/{promotionId}/products")
    public ResponseEntity<List<DimPromotionProductResponse>> getPromotionProducts(
            @PathVariable Long promotionId
    ) {
        return ResponseEntity.ok(
                promotionService.getPromotionProducts(promotionId)
        );
    }

    /** 프로모션 대상 상품 등록 */
    @PostMapping("/{promotionId}/products")
    public ResponseEntity<DimPromotionProductResponse> addPromotionProduct(
            @PathVariable Long promotionId,
            @Valid @RequestBody DimPromotionProductRequest request
    ) {
        DimPromotionProductResponse response =
                promotionService.addProduct(promotionId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    /** 프로모션 대상 상품 제거 */
    @DeleteMapping("/{promotionId}/products/{masterProductId}")
    public ResponseEntity<Void> removePromotionProduct(
            @PathVariable Long promotionId,
            @PathVariable String masterProductId
    ) {
        promotionService.removeProduct(
                promotionId,
                masterProductId
        );

        return ResponseEntity.noContent().build();
    }
}
