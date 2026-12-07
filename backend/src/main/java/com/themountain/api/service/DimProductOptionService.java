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
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DimProductOptionService {

    private final DimProductMasterRepository masterRepository;
    private final DimProductOptionRepository optionRepository;
    private final DimProductRepository productRepository;

    // 상품 마스터의 전체 옵션 조회
    public List<DimProductOption> getOptions(String masterProductId) {
        return optionRepository.findByMasterProductId(masterProductId);
    }

    // 기존 SKU를 상품 마스터에 연결
    @Transactional
    public DimProductOption addOption(
            String masterProductId,
            String skuProductId,
            String color,
            String size
    ) {
        DimProductMaster master = masterRepository.findById(masterProductId)
                .orElseThrow(() -> BusinessRuleException.badRequest(
                        "상품 마스터를 찾을 수 없습니다."
                ));

        DimProduct sku = productRepository.findById(skuProductId)
                .orElseThrow(() -> BusinessRuleException.badRequest(
                        "기존 SKU 상품을 찾을 수 없습니다."
                ));

        if (!Objects.equals(sku.getStyleCode(), master.getStyleCode())) {
            throw BusinessRuleException.badRequest("다른 스타일의 SKU는 이 상품 마스터에 연결할 수 없습니다.");
        }
        if (!Objects.equals(sku.getColor(), color) || !Objects.equals(sku.getSize(), size)) {
            throw BusinessRuleException.badRequest("입력한 색상·사이즈가 SKU에 등록된 값과 다릅니다.");
        }

        if (optionRepository.existsByMasterProductIdAndColorAndSize(
                masterProductId, color, size)) {
            throw BusinessRuleException.badRequest(
                    "이미 등록된 색상 및 사이즈 조합입니다."
            );
        }

        if (optionRepository.findBySkuProductId(skuProductId).isPresent()) {
            throw BusinessRuleException.badRequest(
                    "이미 다른 옵션에 연결된 SKU입니다."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        DimProductOption option = new DimProductOption();
        option.setMasterProductId(master.getMasterProductId());
        option.setSkuProductId(sku.getProductId());
        option.setSkuCode(sku.getProductId());
        option.setColor(color);
        option.setSize(size);
        option.setCreatedAt(now);
        option.setUpdatedAt(now);

        return optionRepository.save(option);
    }

    // 옵션 삭제
    @Transactional
    public void deleteOption(Long optionId) {
        DimProductOption option = optionRepository.findById(optionId)
                .orElseThrow(() -> BusinessRuleException.badRequest(
                        "상품 옵션을 찾을 수 없습니다."
                ));

        // 옵션 연결만 삭제하고 기존 SKU 및 재고 데이터는 유지
        optionRepository.delete(option);
    }
}
