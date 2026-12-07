package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.DimProductMaster;
import com.themountain.api.entity.DimProductOption;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.DimProductOptionRepository;
import com.themountain.api.repository.DimProductRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductSkuService {

    private final DimProductMasterRepository masterRepository;
    private final DimProductOptionRepository optionRepository;
    private final DimProductRepository productRepository;

    /**
     * 색상과 사이즈 조합으로 SKU 자동 생성
     */
    @Transactional
    public List<DimProductOption> createSkus(
            String masterProductId,
            List<String> colors,
            List<String> sizes
    ) {
        DimProductMaster master = masterRepository.findById(masterProductId)
                .orElseThrow(() ->
                        BusinessRuleException.badRequest("상품 마스터를 찾을 수 없습니다."));

        if (colors == null || colors.isEmpty()
                || sizes == null || sizes.isEmpty()) {
            throw BusinessRuleException.badRequest("색상과 사이즈를 입력해야 합니다.");
        }

        List<DimProductOption> createdOptions = new ArrayList<>();

        for (String color : colors) {
            for (String size : sizes) {

                if (color == null || color.isBlank()
                        || size == null || size.isBlank()) {
                    throw BusinessRuleException.badRequest(
                            "색상과 사이즈는 비어 있을 수 없습니다.");
                }

                if (optionRepository
                        .existsByMasterProductIdAndColorAndSize(
                                masterProductId, color, size)) {
                    continue;
                }

                String skuProductId = UUID.randomUUID().toString();
                LocalDateTime now = LocalDateTime.now();

                // 기존 재고 시스템과 연결되는 SKU 상품 생성
                DimProduct product = new DimProduct();
                product.setProductId(skuProductId);
                product.setStyleCode(master.getStyleCode());
                product.setProductName(master.getProductName());
                product.setCategoryId(master.getCategoryId());
                product.setSeason(master.getSeason());
                product.setColor(color);
                product.setSize(size);
                product.setBrandLine(master.getBrandLine());
                product.setBrandId(master.getBrandId());
                product.setImageUrl(master.getImageUrl());
                product.setStatusCode(InventoryService.PRODUCT_COMING);
                product.setCreatedAt(now);
                product.setUpdatedAt(now);

                productRepository.save(product);

                // 마스터와 기존 SKU 연결
                DimProductOption option = new DimProductOption();
                option.setMasterProductId(masterProductId);
                option.setSkuProductId(skuProductId);
                option.setSkuCode(skuProductId);
                option.setColor(color);
                option.setSize(size);
                option.setCreatedAt(now);
                option.setUpdatedAt(now);

                createdOptions.add(optionRepository.save(option));
            }
        }

        return createdOptions;
    }
}
