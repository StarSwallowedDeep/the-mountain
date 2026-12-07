package com.themountain.api.service;

import com.themountain.api.dto.inventory.FactStockAdjustmentRequest;
import com.themountain.api.dto.inventory.FactStockAdjustmentResponse;
import com.themountain.api.entity.FactStockAdjustment;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.repository.FactStockAdjustmentRepository;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 재고 실사 보정. 실물을 센 수량과 전산 재고의 차이를 기록하고 재고 원장에 '조정' 거래를 남긴다.
 * 창고 또는 매장(오프라인 매장 재고) 중 한 곳을 보정한다.
 * 수정·삭제는 없고, 잘못 입력했다면 새 보정으로 다시 맞춘다(원장은 고치지 않는 기록).
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockAdjustmentService {

    private final FactStockAdjustmentRepository adjustmentRepo;
    private final FactInventoryTransactionRepository txnRepo;
    private final InventoryService inventoryService;
    private final ProductReferences products;
    private final MasterReferences refs;

    public Page<FactStockAdjustmentResponse> list(Pageable pageable) {
        return ResponseNames.fillPage(adjustmentRepo.findAll(pageable).map(FactStockAdjustmentResponse::from));
    }

    public Optional<FactStockAdjustmentResponse> get(Long id) {
        return ResponseNames.fillOptional(adjustmentRepo.findById(id).map(FactStockAdjustmentResponse::from));
    }

    @Transactional
    public FactStockAdjustmentResponse create(FactStockAdjustmentRequest request) {
        boolean hasWarehouse = request.getWarehouseId() != null && !request.getWarehouseId().isBlank();
        boolean hasStore = request.getStoreId() != null;
        if (hasWarehouse == hasStore) {
            throw BusinessRuleException.badRequest("창고 또는 매장 중 하나만 선택해 주세요.");
        }
        products.product(request.getProductId());
        if (hasWarehouse) refs.warehouse(request.getWarehouseId());
        else refs.store(request.getStoreId());
        LocalDate date = request.getAdjustDate();
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("보정일은 오늘 이후로 등록할 수 없습니다.");
        }

        // 전산 재고는 상품 행을 잠근 뒤에 읽는다(보정 직후 다른 출고가 끼어들지 않게).
        inventoryService.lockProduct(request.getProductId());
        int systemQty;
        if (hasWarehouse) {
            Long sum = txnRepo.sumSellableQty(request.getProductId(), request.getWarehouseId());
            systemQty = sum == null ? 0 : sum.intValue();
        } else {
            systemQty = inventoryService.getStoreQty(request.getProductId(), request.getStoreId());
        }
        int counted = request.getCountedQty();
        if (hasWarehouse) {
            long reserved = inventoryService.getReservedQtyAt(request.getProductId(), request.getWarehouseId());
            if (counted < reserved) {
                throw BusinessRuleException.badRequest("실사 수량이 주문에 예약된 수량(" + reserved
                        + "개)보다 적을 수 없습니다. 예약된 주문을 먼저 처리해 주세요.");
            }
        }
        int diff = counted - systemQty;
        if (diff == 0) {
            throw BusinessRuleException.badRequest("전산 재고(" + systemQty + "개)와 실사 수량이 같아 보정할 내용이 없습니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        FactStockAdjustment adjustment = new FactStockAdjustment();
        adjustment.setProductId(request.getProductId());
        adjustment.setWarehouseId(hasWarehouse ? request.getWarehouseId() : null);
        adjustment.setStoreId(hasStore ? request.getStoreId() : null);
        adjustment.setSystemQty(systemQty);
        adjustment.setCountedQty(counted);
        adjustment.setDiffQty(diff);
        adjustment.setAdjustDate(date);
        adjustment.setReason(request.getReason().trim());
        adjustment.setCreatedAt(now);
        adjustment.setUpdatedAt(now);
        FactStockAdjustment saved = adjustmentRepo.save(adjustment);

        String refId = String.valueOf(saved.getAdjustmentId());
        if (hasWarehouse) {
            inventoryService.recordTxn(saved.getProductId(), saved.getWarehouseId(), "조정", diff,
                    InventoryService.INV_NORMAL, "실사보정", refId, now);
            inventoryService.syncStatus(saved.getProductId());
        } else {
            inventoryService.recordTxnAt(saved.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(saved.getStoreId()), "조정", diff, InventoryService.INV_NORMAL, "실사보정", refId, now);
        }
        log.info("[StockAdjustment] 실사 보정 adjustmentId={} productId={} 전산={} 실사={} 차이={}",
                saved.getAdjustmentId(), saved.getProductId(), systemQty, counted, diff);
        return ResponseNames.fillOne(FactStockAdjustmentResponse.from(saved));
    }
}