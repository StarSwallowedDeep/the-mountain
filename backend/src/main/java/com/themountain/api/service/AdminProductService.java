package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.masterdata.DimProductResponse;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.repository.DimProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminProductService {

    private final DimProductRepository productRepo;
    private final InventoryService inventoryService;

    /** 화면에 보이는 SKU 들만 한 번에 조회한다(상품 목록 한 페이지의 옵션 상태·이미지용). */
    public List<DimProductResponse> getProductsByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return ResponseNames.fillList(productRepo.findAllById(ids).stream().map(DimProductResponse::from).toList());
    }

    /** 수동 판매 상태 변경: 판매 중단(단종) 또는 판매 재개(판매중 → 재고에 맞춰 자동 보정) */
    @Transactional
    public DimProductResponse changeStatus(String productId, String statusCode) {
        if (!InventoryService.PRODUCT_DISCONTINUED.equals(statusCode)
                && !InventoryService.PRODUCT_ON_SALE.equals(statusCode)) {
            throw BusinessRuleException.badRequest("수동으로는 '단종'(판매 중단) 또는 '판매중'(판매 재개)만 지정할 수 있습니다.");
        }
        DimProduct product = inventoryService.lockProduct(productId);
        product.setStatusCode(statusCode);
        product.setUpdatedAt(LocalDateTime.now());
        productRepo.save(product);
        if (InventoryService.PRODUCT_ON_SALE.equals(statusCode)) {
            inventoryService.syncStatus(productId);  // 재고가 없으면 품절/입고예정으로 보정
        }
        return ResponseNames.fillOne(DimProductResponse.from(productRepo.findById(productId).orElseThrow()));
    }

}
