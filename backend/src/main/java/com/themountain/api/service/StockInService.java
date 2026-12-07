package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.entity.FactProductionOrder;
import com.themountain.api.entity.FactStockIn;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimWarehouseRepository;
import com.themountain.api.repository.FactProductionOrderRepository;
import com.themountain.api.repository.FactStockInRepository;
import com.themountain.api.service.support.TransactionReferences;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 입고 등록 → 재고 원장 자동 반영.
 * 원장은 고치지 않는 기록이라, 입고를 삭제하면 반대 부호의 '조정' 행을 추가한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockInService {

    private static final String SOURCE_PURCHASE = "구매입고";
    private static final String SOURCE_RETURN = "반품입고";
    private static final String SOURCE_PRODUCTION = "생산입고";
    private static final String SOURCE_EXCHANGE_RETURN = "교환회수입고";

    private final FactStockInRepository stockInRepo;
    private final FactProductionOrderRepository productionOrderRepo;
    private final DimProductRepository productRepo;
    private final DimWarehouseRepository warehouseRepo;
    private final InventoryService inventoryService;
    private final TransactionReferences txRefs;

    @Transactional
    public FactStockIn create(FactStockIn in) {
        if (in.getProductId() == null || !productRepo.existsById(in.getProductId())) {
            throw BusinessRuleException.badRequest("존재하지 않는 상품입니다: " + in.getProductId());
        }
        if (in.getWarehouseId() == null || !warehouseRepo.existsById(in.getWarehouseId())) {
            throw BusinessRuleException.badRequest("존재하지 않는 창고입니다: " + in.getWarehouseId());
        }
        if (in.getQty() == null || in.getQty() <= 0) {
            throw BusinessRuleException.badRequest("입고 수량은 1 이상이어야 합니다.");
        }
        if (in.getSourceType() == null || in.getSourceType().isBlank()) {
            throw BusinessRuleException.badRequest("입고 구분(생산입고/구매입고/반품입고)은 필수입니다.");
        }
        if (SOURCE_RETURN.equals(in.getSourceType())) {
            throw BusinessRuleException.badRequest("반품입고는 반품 검수를 완료하면 자동으로 기록됩니다. 직접 등록할 수 없습니다.");
        }
        if (!SOURCE_PURCHASE.equals(in.getSourceType()) && !SOURCE_PRODUCTION.equals(in.getSourceType())) {
            throw BusinessRuleException.badRequest("입고 구분은 구매입고/생산입고 중 하나여야 합니다.");
        }
        if (!SOURCE_PRODUCTION.equals(in.getSourceType())) in.setProdOrderId(null);
        in.setReturnId(null);
        txRefs.productionOrder(in.getProdOrderId());
        checkSourceQuota(in);
        LocalDateTime now = LocalDateTime.now();
        if (in.getStockInDate() == null) {
            throw BusinessRuleException.badRequest("입고일을 입력해 주세요.");
        }
        if (in.getStockInDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("입고일은 오늘 이후로 등록할 수 없습니다.");
        }
        in.setStockInId(null);
        in.setCreatedAt(now);
        in.setUpdatedAt(now);

        inventoryService.lockProduct(in.getProductId());
        FactStockIn saved = stockInRepo.save(in);
        inventoryService.recordTxn(saved.getProductId(), saved.getWarehouseId(), "입고", saved.getQty(),
                invStatus(saved), "입고", String.valueOf(saved.getStockInId()), now);
        inventoryService.syncStatus(saved.getProductId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        FactStockIn in = stockInRepo.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("입고 내역을 찾을 수 없습니다: " + id));
        if (SOURCE_RETURN.equals(in.getSourceType()) || SOURCE_EXCHANGE_RETURN.equals(in.getSourceType())) {
            throw BusinessRuleException.badRequest("반품·교환 검수로 기록된 입고는 삭제할 수 없습니다.");
        }
        inventoryService.lockProduct(in.getProductId());

        String status = invStatus(in);
        // 정상 재고로 들어온 입고라면(어느 창고든), 취소 후 그 창고 재고가 음수가 되거나 예약분을 못 채우지 않는지 확인
        if (InventoryService.INV_NORMAL.equals(status)) {
            long available = inventoryService.getAvailableQtyAt(in.getProductId(), in.getWarehouseId());
            if (available < in.getQty()) {
                throw BusinessRuleException.badRequest("이미 출고되거나 주문에 예약된 수량이 있어 삭제할 수 없습니다. (창고 재고 중 내줄 수 있는 수량 "
                        + Math.max(available, 0L) + "개, 입고 수량 " + in.getQty() + "개)");
            }
        }
        LocalDateTime now = LocalDateTime.now();
        inventoryService.recordTxn(in.getProductId(), in.getWarehouseId(), "조정", -in.getQty(),
                status, "입고취소", String.valueOf(id), now);
        stockInRepo.deleteById(id);
        inventoryService.syncStatus(in.getProductId());
    }

    // 생산입고는 생산 주문에 연결하고 누적 입고 수량이 주문 수량을 넘지 못하게 한다. 원천 행을 먼저 잠근 뒤 합계를 본다.
    private void checkSourceQuota(FactStockIn in) {
        if (SOURCE_PRODUCTION.equals(in.getSourceType())) {
            if (in.getProdOrderId() == null || in.getProdOrderId().isBlank()) {
                throw BusinessRuleException.badRequest("생산입고는 생산 주문을 선택해야 합니다.");
            }
            FactProductionOrder order = productionOrderRepo.findByIdForUpdate(in.getProdOrderId())
                    .orElseThrow(() -> BusinessRuleException.badRequest("선택한 생산 주문을 찾을 수 없습니다."));
            if ("취소".equals(order.getStatus())) {
                throw BusinessRuleException.badRequest("취소된 생산 주문은 입고할 수 없습니다.");
            }
            if (!order.getProductId().equals(in.getProductId())) {
                throw BusinessRuleException.badRequest("입고 상품이 생산 주문의 상품과 다릅니다.");
            }
            long received = stockInRepo.sumProductionInQty(order.getProdOrderId());
            if (received + in.getQty() > order.getOrderQty()) {
                throw BusinessRuleException.badRequest("생산입고 수량의 합이 생산 주문 수량을 넘을 수 없습니다. (주문 수량 "
                        + order.getOrderQty() + "개, 기입고 " + received + "개)");
            }
        }
    }

    private String invStatus(FactStockIn in) {
        return SOURCE_RETURN.equals(in.getSourceType()) ? InventoryService.INV_RETURN : InventoryService.INV_NORMAL;
    }
}
