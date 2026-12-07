package com.themountain.api.service;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.dto.promotion.DimPromotionProductRequest;
import com.themountain.api.dto.promotion.DimPromotionProductResponse;
import com.themountain.api.dto.promotion.DimPromotionRequest;
import com.themountain.api.dto.promotion.DimPromotionResponse;
import com.themountain.api.entity.DimPromotion;
import com.themountain.api.repository.DimPromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.themountain.api.repository.DimEventRepository;
import com.themountain.api.repository.MartEventSalesRepository;

/**
 * 상품 할인 프로모션 업무 로직.
 *
 * FIXED_PRICE:
 * 상품별 행사 판매 가격을 직접 지정한다.
 *
 * PERCENTAGE:
 * 상품 정상가에 일괄 할인율을 적용한다.
 *
 * 프로모션 대상은 SKU가 아닌 상품 마스터 ID로 관리한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromotionService {

    static final ZoneId BUSINESS_TIME_ZONE =
            ZoneId.of("Asia/Seoul");

    static final String FIXED_PRICE = "FIXED_PRICE";
    static final String PERCENTAGE = "PERCENTAGE";

    private final DimPromotionRepository promotionRepository;
    private final DimEventRepository eventRepository;
    private final MartEventSalesRepository martEventSalesRepository;
    private final PromotionSellingPriceService promotionSellingPriceService;
    private final PromotionProductManagementService promotionProductManagementService;

    /** 전체 프로모션 조회 */
    public List<DimPromotionResponse> getPromotions() {
        return promotionRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toPromotionResponse)
                .toList();
    }

    /** 어드민 목록용 페이지 조회(검색·기간·정렬은 공통 리포지토리가 처리한다) */
    public Page<DimPromotionResponse> getPromotionPage(Pageable pageable) {
        return promotionRepository.findAll(pageable).map(this::toPromotionResponse);
    }

    /** 프로모션 상세 조회 */
    public DimPromotionResponse getPromotion(Long promotionId) {
        return toPromotionResponse(findPromotion(promotionId));
    }

    /** 프로모션 등록 */
    @Transactional
    public DimPromotionResponse createPromotion(DimPromotionRequest request) {
        validatePromotionRequest(request);

        String name = request.getPromotionName().trim();

        if (promotionRepository.existsByPromotionName(name)) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "같은 이름의 프로모션이 이미 존재합니다."
            );
        }

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_TIME_ZONE);

        DimPromotion promotion = new DimPromotion();

        applyRequest(promotion, request);

        promotion.setCreatedAt(now);
        promotion.setUpdatedAt(now);

        return toPromotionResponse(
                promotionRepository.save(promotion)
        );
    }

    /** 프로모션 수정 */
    @Transactional
    public DimPromotionResponse updatePromotion(
            Long promotionId,
            DimPromotionRequest request
    ) {
        DimPromotion promotion = findPromotion(promotionId);

        validatePromotionRequest(request);

        String requestedName = request.getPromotionName().trim();

        if (!promotion.getPromotionName().equals(requestedName)
                && promotionRepository.existsByPromotionName(requestedName)) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "같은 이름의 프로모션이 이미 존재합니다."
            );
        }

        promotionProductManagementService.validatePromotionUpdate(
                promotionId,
                promotion,
                request
        );

        applyRequest(promotion, request);

        promotion.setUpdatedAt(
                LocalDateTime.now(BUSINESS_TIME_ZONE)
        );

        return toPromotionResponse(
                promotionRepository.save(promotion)
        );
    }

    /** 프로모션 삭제 및 연결 상품 삭제 */
    @Transactional
    public void deletePromotion(Long promotionId) {
        findPromotion(promotionId);

        promotionProductManagementService.deleteLinkedProducts(promotionId);
        // 이 프로모션에 연결된 이벤트는 연결만 풀고 남긴다(이후 집계는 기간 전체 매출 기준).
        eventRepository.findByPromotionId(promotionId).forEach(event -> {
            event.setPromotionId(null);
            eventRepository.save(event);
            // 집계 기준이 바뀌므로 이전 집계 행은 비우고, 다음 새벽 집계(또는 집계 버튼)에서 다시 만든다.
            martEventSalesRepository.deleteByEventId(event.getEventId());
        });
        promotionRepository.deleteById(promotionId);
    }

    /** 프로모션에 등록된 상품 조회 */
    public List<DimPromotionProductResponse> getPromotionProducts(
            Long promotionId
    ) {
        return promotionProductManagementService.getPromotionProducts(promotionId);
    }

    /**
     * 상품 마스터 기준 현재 최종 판매가격 조회를 전용 Service에 위임한다.
     * 프로모션이 없으면 정상 판매가격을 반환하고, 적용 가능한 행사 가격이 있으면 해당 가격을 반환한다.
     */
    public BigDecimal getCurrentSellingPrice(
            String masterProductId,
            BigDecimal regularPrice
    ) {
        return promotionSellingPriceService.getCurrentSellingPrice(
                masterProductId,
                regularPrice
        );
    }

    /** 지정한 날짜 기준 최종 판매가격 (판매일 기준 계산용) */
    public BigDecimal getSellingPriceOn(
            String masterProductId,
            BigDecimal regularPrice,
            LocalDate date
    ) {
        return promotionSellingPriceService.getSellingPriceOn(
                masterProductId,
                regularPrice,
                date
        );
    }


    /** 프로모션 대상 상품 등록 */
    @Transactional
    public DimPromotionProductResponse addProduct(
            Long promotionId,
            DimPromotionProductRequest request
    ) {
        return promotionProductManagementService.addProduct(
                promotionId,
                request
        );
    }

    /** 프로모션 대상 상품 제거 */
    @Transactional
    public void removeProduct(
            Long promotionId,
            String masterProductId
    ) {
        promotionProductManagementService.removeProduct(
                promotionId,
                masterProductId
        );
    }

    private DimPromotion findPromotion(Long promotionId) {
        return promotionRepository.findById(promotionId)
                .orElseThrow(() -> new BusinessRuleException(
                        HttpStatus.NOT_FOUND,
                        "프로모션을 찾을 수 없습니다."
                ));
    }

    /** 프로모션 등록 및 수정값 검증 */
    private void validatePromotionRequest(DimPromotionRequest request) {

        if (request == null) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "프로모션 요청 정보가 없습니다."
            );
        }

        String name = request.getPromotionName() == null
                ? ""
                : request.getPromotionName().trim();

        if (name.isBlank()) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "프로모션명은 필수입니다."
            );
        }

        if (request.getStartDate() == null
                || request.getEndDate() == null
                || request.getEndDate()
                        .isBefore(request.getStartDate())) {

            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "행사 종료일은 시작일보다 빠를 수 없습니다."
            );
        }

        String type = request.getPromotionType();

        if (!FIXED_PRICE.equals(type)
                && !PERCENTAGE.equals(type)) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 할인 방식입니다."
            );
        }

        if (PERCENTAGE.equals(type)) {

            BigDecimal rate = request.getDiscountRate();

            if (rate == null
                    || rate.compareTo(BigDecimal.ZERO) <= 0
                    || rate.compareTo(new BigDecimal("99.99")) > 0) {

                throw new BusinessRuleException(
                        HttpStatus.BAD_REQUEST,
                        "일괄 할인율은 0% 초과 99.99% 이하여야 합니다."
                );
            }

        } else if (request.getDiscountRate() != null) {

            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "고정 행사 가격 방식에서는 할인율을 입력하지 않습니다."
            );
        }
    }

    private void applyRequest(
            DimPromotion promotion,
            DimPromotionRequest request
    ) {
        promotion.setPromotionName(
                request.getPromotionName().trim()
        );

        promotion.setPromotionType(request.getPromotionType());
        promotion.setDiscountRate(request.getDiscountRate());
        promotion.setStartDate(request.getStartDate());
        promotion.setEndDate(request.getEndDate());
        promotion.setDescription(request.getDescription());
        promotion.setIsActive(request.getIsActive());
    }

    private DimPromotionResponse toPromotionResponse(
            DimPromotion promotion
    ) {
        DimPromotionResponse response = new DimPromotionResponse();
        DtoEntityMapper.copyAllProperties(promotion, response);
        response.setStatus(resolveStatus(promotion));
        return response;
    }

    private String resolveStatus(DimPromotion promotion) {

        if (!"Y".equalsIgnoreCase(promotion.getIsActive())) {
            return "INACTIVE";
        }

        LocalDate today =
                LocalDate.now(BUSINESS_TIME_ZONE);

        if (today.isBefore(promotion.getStartDate())) {
            return "SCHEDULED";
        }

        if (today.isAfter(promotion.getEndDate())) {
            return "ENDED";
        }

        return "ACTIVE";
    }

    /** 행사 상품 응답 생성 */
    

    /** 고정 행사 가격의 할인율 자동 계산 */

}
