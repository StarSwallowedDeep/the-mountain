package com.themountain.api.service;

import com.themountain.api.dto.finance.FactSalesRequest;
import com.themountain.api.dto.finance.FactSalesResponse;
import com.themountain.api.entity.DimProductOption;
import com.themountain.api.entity.FactCostCalculation;
import com.themountain.api.entity.FactSales;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimProductOptionRepository;
import com.themountain.api.repository.FactCostCalculationRepository;
import com.themountain.api.repository.FactSalesRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;
import com.themountain.api.service.support.ReferenceConsistency;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * FactSales의 조회·등록과 DTO 변환을 담당한다.
 * 쇼핑몰 판매는 구매확정·반품 때 자동으로 기록되고, 이 서비스의 등록은 오프라인 매장 판매 등록(매장 필수, 고객 없음)이다.
 * 매출액·원가는 서버가 계산한다.
 */
@Service
public class FactSalesService extends AbstractJpaDtoCrudService<FactSales, Long, FactSalesRequest, FactSalesResponse> {
    private final MasterReferences refs;
    private final ProductReferences products;
    private final ReferenceConsistency consistency;
    private final FactSalesRepository salesRepository;
    private final InventoryService inventoryService;
    private final DimProductOptionRepository optionRepository;
    private final ProductMasterPriceService priceService;
    private final PromotionService promotionService;
    private final FactCostCalculationRepository costRepository;

    public FactSalesService(FactSalesRepository repository, MasterReferences refs, ProductReferences products,
                            ReferenceConsistency consistency, InventoryService inventoryService,
                            DimProductOptionRepository optionRepository, ProductMasterPriceService priceService,
                            PromotionService promotionService, FactCostCalculationRepository costRepository) {
        super(repository, FactSalesRequest::toEntity, FactSalesResponse::from);
        this.refs = refs;
        this.products = products;
        this.consistency = consistency;
        this.salesRepository = repository;
        this.inventoryService = inventoryService;
        this.optionRepository = optionRepository;
        this.priceService = priceService;
        this.promotionService = promotionService;
        this.costRepository = costRepository;
    }

    @Override
    protected void validate(FactSalesRequest request) {
        if (request.getStoreId() == null) {
            throw BusinessRuleException.badRequest("매장을 선택해 주세요. 오프라인 판매는 매장 기준으로 기록합니다.");
        }
        if (request.getSaleDate() != null && request.getSaleDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("판매일은 오늘 이후로 등록할 수 없습니다.");
        }
        products.product(request.getProductId());
        refs.channel(request.getChannelId());
        refs.store(request.getStoreId());
        consistency.storeChannel(request.getStoreId(), request.getChannelId());
    }

    /** 오프라인 판매를 등록하고, 해당 매장의 재고(위치 유형 매장)에서 판매 수량을 뺀다. 매장 재고가 모자라면 막는다. */
    @Override
    @Transactional
    public FactSalesResponse create(FactSalesRequest request) {
        validate(request);
        // 금액은 서버가 판매일 기준으로 정한다: 매출액 = 판매일에 적용되는 판매가(정상가 + 그날 진행 중 프로모션) x 수량, 할인금액 = (정상가 - 적용가) x 수량(쿠폰금액은 0), 원가 = 판매일 이전 최신 원가(상품 1개당) x 수량
        BigDecimal quantity = BigDecimal.valueOf(request.getQty());
        BigDecimal[] prices = pricesOn(request.getProductId(), request.getSaleDate()); // [정상가, 적용가]
        request.setSalesAmount(prices[1].multiply(quantity));
        request.setDiscountAmount(prices[0].subtract(prices[1]).max(BigDecimal.ZERO).multiply(quantity)
                .setScale(0, RoundingMode.HALF_UP));
        request.setCouponAmount(BigDecimal.ZERO);
        request.setCostAmount(unitCostOn(request.getProductId(), request.getSaleDate()).multiply(quantity));
        inventoryService.lockProduct(request.getProductId());
        int storeQty = inventoryService.getStoreQty(request.getProductId(), request.getStoreId());
        if (request.getQty() > storeQty) {
            throw BusinessRuleException.badRequest("매장 재고가 부족합니다. (매장 재고 " + storeQty + "개, 판매 "
                    + request.getQty() + "개) 매장 출고·폐기 메뉴의 매장출고로 먼저 재고를 채워 주세요.");
        }
        FactSalesResponse saved = super.create(request);
        inventoryService.recordTxnAt(request.getProductId(), InventoryService.LOC_STORE,
                String.valueOf(request.getStoreId()), "출고", -request.getQty(), InventoryService.INV_NORMAL,
                "매장판매", String.valueOf(saved.getOrderItemId()), LocalDateTime.now());
        return saved;
    }

    /** 판매일 기준 [정상가, 적용가(정상가 + 그날 진행 중 프로모션)]. 정상가가 없으면 등록을 막는다. */
    private BigDecimal[] pricesOn(String skuProductId, LocalDate saleDate) {
        DimProductOption option = optionRepository.findBySkuProductId(skuProductId)
                .orElseThrow(() -> BusinessRuleException.badRequest("상품 옵션 정보를 찾을 수 없어 판매가를 계산할 수 없습니다."));
        BigDecimal regularPrice = priceService.findPriceOn(option.getMasterProductId(), saleDate)
                .orElseThrow(() -> BusinessRuleException.badRequest("판매일(" + saleDate + ") 기준 적용 가격이 없습니다. 상품 가격 이력을 확인해 주세요."));
        return new BigDecimal[]{regularPrice, promotionService.getSellingPriceOn(option.getMasterProductId(), regularPrice, saleDate)};
    }

    /** 판매일 이전(포함) 가장 최근 원가(상품 1개당). 없으면 등록을 막는다. */
    private BigDecimal unitCostOn(String skuProductId, LocalDate saleDate) {
        FactCostCalculation cost = costRepository
                .findFirstByProductIdAndCostDateLessThanEqualOrderByCostDateDescCostIdDesc(skuProductId, saleDate)
                .orElseThrow(() -> noCost(saleDate));
        if (cost.getTotalCost() == null) {
            throw noCost(saleDate);
        }
        return cost.getTotalCost();
    }

    private BusinessRuleException noCost(LocalDate saleDate) {
        return BusinessRuleException.badRequest("판매일(" + saleDate + ") 기준 적용 원가가 없습니다. 상품·MD > 비용 계산에서 이 상품(SKU)의 원가를 먼저 등록해 주세요.");
    }

    /** 주문에서 자동으로 기록된 판매(구매확정·반품 차감)는 삭제할 수 없다. 오프라인 입력 건만 삭제한다. */
    @Override
    @Transactional
    public void deleteById(Long id) {
        FactSales row = salesRepository.findById(id).orElse(null);
        if (row != null && (row.getSourceOrderItemSeq() != null || row.getSourceReturnId() != null)) {
            throw BusinessRuleException.badRequest("주문에서 자동으로 기록된 판매 실적은 삭제할 수 없습니다. 오프라인 입력 건만 삭제할 수 있습니다.");
        }
        if (row != null && row.getStoreId() != null) {
            // 오프라인 판매를 지우면 판매했던 수량을 매장 재고로 되돌린다.
            inventoryService.lockProduct(row.getProductId());
            inventoryService.recordTxnAt(row.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(row.getStoreId()), "조정", row.getQty(), InventoryService.INV_NORMAL,
                    "판매삭제", String.valueOf(id), LocalDateTime.now());
        }
        super.deleteById(id);
    }
}
