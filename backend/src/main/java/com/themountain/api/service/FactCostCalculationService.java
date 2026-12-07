package com.themountain.api.service;

import com.themountain.api.dto.finance.FactCostCalculationRequest;
import com.themountain.api.dto.finance.FactCostCalculationResponse;
import com.themountain.api.entity.FactCostCalculation;
import com.themountain.api.repository.FactCostCalculationRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.CostAmounts;
import com.themountain.api.service.support.ProductReferences;
import com.themountain.api.service.support.ResponseNames;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

/** FactCostCalculation의 조회·등록과 DTO 변환을 담당한다. 합계원가는 서버가 계산한다. */
@Service
public class FactCostCalculationService extends AbstractJpaDtoCrudService<FactCostCalculation, Long, FactCostCalculationRequest, FactCostCalculationResponse> {
    private final ProductReferences products;
    private final FactCostCalculationRepository costRepository;

    public FactCostCalculationService(FactCostCalculationRepository repository, ProductReferences products) {
        super(repository, FactCostCalculationRequest::toEntity, FactCostCalculationResponse::from);
        this.products = products;
        this.costRepository = repository;
    }

    @Override
    protected void validate(FactCostCalculationRequest request) {
        products.product(request.getProductId());
    }

    // 합계원가 = 소재비 + 부자재비 + 임가공비 + 물류비. SalesRecordingService 가 이 값을 상품 1개당 원가로 읽는다(의미 동일).
    // 카테고리는 요청으로 받지 않고 선택한 SKU의 카테고리를 서버가 채운다.
    @Override
    @Transactional
    public FactCostCalculationResponse create(FactCostCalculationRequest request) {
        validate(request);
        if (request.getCostDate() != null && costRepository.existsByProductIdAndCostDate(request.getProductId(), request.getCostDate())) {
            throw BusinessRuleException.badRequest("같은 상품·같은 날짜의 원가가 이미 등록되어 있습니다. 다른 날짜로 등록해 주세요.");
        }
        FactCostCalculation entity = request.toEntity();
        entity.setCategoryId(products.productCategoryId(request.getProductId()));
        entity.setMaterialCost(CostAmounts.nonNegative(entity.getMaterialCost(), "소재비"));
        entity.setSubMaterialCost(CostAmounts.nonNegative(entity.getSubMaterialCost(), "부자재비"));
        entity.setLaborCost(CostAmounts.nonNegative(entity.getLaborCost(), "임가공비"));
        entity.setLogisticsCost(CostAmounts.nonNegative(entity.getLogisticsCost(), "물류비"));
        entity.setTotalCost(entity.getMaterialCost().add(entity.getSubMaterialCost())
                .add(entity.getLaborCost()).add(entity.getLogisticsCost()));
        return ResponseNames.fillOne(FactCostCalculationResponse.from(save(entity)));
    }
}
