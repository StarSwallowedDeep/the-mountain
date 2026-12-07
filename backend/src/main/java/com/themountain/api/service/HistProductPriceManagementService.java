package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.history.HistProductPriceRequest;
import com.themountain.api.dto.history.HistProductPriceResponse;
import com.themountain.api.entity.HistProductPrice;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.HistProductPriceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

/** 상품 가격 이력 관리와 기존 가격 검증 규칙을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistProductPriceManagementService {
    private final HistProductPriceRepository repository;
    private final DimProductMasterRepository masterRepository;
    private final ProductMasterPriceService priceService;

    public List<HistProductPriceResponse> listByProduct(String masterProductId) {
        validateMasterProductId(masterProductId);
        return ResponseNames.fillList(repository.findByProductId(masterProductId).stream()
                .map(HistProductPriceResponse::from)
                .toList());
    }

    @Transactional
    public HistProductPriceResponse create(HistProductPriceRequest request) {
        if (request == null) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "가격 등록 정보가 없습니다."
            );
        }

        validateMasterProductId(request.getProductId());
        validatePricePeriod(
                request.getPrice(),
                request.getEffectiveFrom(),
                request.getEffectiveTo()
        );

        try {
            HistProductPrice saved = priceService.createPrice(request.toEntity());
            return ResponseNames.fillOne(HistProductPriceResponse.from(saved));
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage(),
                    e
            );
        } catch (IllegalStateException e) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    e.getMessage(),
                    e
            );
        }
    }

    @Transactional
    public HistProductPriceResponse update(Long id, HistProductPriceRequest request) {
        if (request == null) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "가격 수정 정보가 없습니다."
            );
        }

        HistProductPrice existing = repository.findById(id)
                .orElseThrow(() -> new BusinessRuleException(
                        HttpStatus.NOT_FOUND,
                        "가격 이력을 찾을 수 없습니다."
                ));

        validateMasterProductId(existing.getProductId());

        if (request.getProductId() != null
                && !existing.getProductId().equals(request.getProductId())) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "가격 이력의 상품 마스터 ID는 변경할 수 없습니다."
            );
        }

        try {
            return ResponseNames.fillOne(HistProductPriceResponse.from(priceService.updateEffectiveTo(id, request.getEffectiveTo())));
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage(),
                    e
            );
        } catch (IllegalStateException e) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    e.getMessage(),
                    e
            );
        }
    }

    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    @Transactional
    public void delete(Long id) {
        try {
            priceService.deletePrice(id);
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    HttpStatus.NOT_FOUND,
                    e.getMessage(),
                    e
            );
        }
    }

    /** 상품 마스터 ID만 허용한다. SKU ID는 가격 이력 조회 키로 사용할 수 없다. */
    private void validateMasterProductId(String masterProductId) {
        if (masterProductId == null || masterProductId.isBlank()) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "상품 마스터 ID는 필수입니다. SKU ID는 사용할 수 없습니다."
            );
        }

        if (!masterRepository.existsById(masterProductId)) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "존재하는 상품 마스터 ID가 아닙니다. master_product_id를 사용하세요."
            );
        }
    }

    /** 가격 및 적용 기간 검증. 기존 Controller 검증 조건을 그대로 유지한다. */
    private void validatePricePeriod(
            BigDecimal price,
            LocalDate effectiveFrom,
            LocalDate effectiveTo
    ) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "가격은 0보다 커야 합니다."
            );
        }

        if (effectiveFrom == null) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "적용 시작일은 필수입니다."
            );
        }

        if (effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "적용 종료일은 적용 시작일보다 빠를 수 없습니다."
            );
        }
    }
}
