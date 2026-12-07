package com.themountain.api.service;

import com.themountain.api.dto.inventory.FactStockOutRequest;
import com.themountain.api.dto.inventory.FactStockOutResponse;
import com.themountain.api.entity.FactStockOut;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactStockOutRepository;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 매장 출고·폐기 출고 수동 등록 → 재고 원장 자동 반영. 두 유형 모두 매장이 필수다.
 * 매장 출고는 창고 재고를 줄이고 도착 매장의 재고(위치 유형 '매장')를 같은 수량만큼 늘린다.
 * 폐기 출고는 매장 재고만 줄인다(창고는 입력하지 않으며, 창고 쪽 정정은 재고 실사 보정으로 한다).
 * 채널 출고·교환 출고는 배송·교환이 자동으로 만들므로 여기서 다루지 않는다.
 * 원장은 고치지 않는 기록이라, 삭제하면 반대 부호의 '조정' 행을 추가한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockOutService {

    public static final String DEST_STORE = "매장출고";
    public static final String DEST_DISPOSAL = "폐기출고";
    private static final Set<String> MANUAL_TYPES = Set.of(DEST_STORE, DEST_DISPOSAL);

    private final FactStockOutRepository stockOutRepo;
    private final InventoryService inventoryService;
    private final ProductReferences products;
    private final MasterReferences refs;

    @Transactional
    public FactStockOutResponse create(FactStockOutRequest request) {
        String destType = request.getDestType().trim();
        if (!MANUAL_TYPES.contains(destType)) {
            throw BusinessRuleException.badRequest("출고 유형은 매장출고 또는 폐기출고만 등록할 수 있습니다.");
        }
        products.product(request.getProductId());
        boolean hasWarehouse = request.getWarehouseId() != null && !request.getWarehouseId().isBlank();
        if (DEST_STORE.equals(destType) && !hasWarehouse) {
            throw BusinessRuleException.badRequest("출발 창고를 선택해 주세요.");
        }
        if (hasWarehouse && DEST_STORE.equals(destType)) refs.warehouse(request.getWarehouseId());
        refs.store(request.getStoreId());
        if (request.getStoreId() == null) {
            throw BusinessRuleException.badRequest(DEST_STORE.equals(destType)
                    ? "매장 출고는 도착 매장을 선택해야 합니다." : "폐기 출고는 폐기할 매장을 선택해야 합니다.");
        }
        if (DEST_DISPOSAL.equals(destType) && (request.getReason() == null || request.getReason().isBlank())) {
            throw BusinessRuleException.badRequest("폐기 출고는 사유를 입력해야 합니다.");
        }
        LocalDate date = request.getStockOutDate();
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("출고일은 오늘 이후로 등록할 수 없습니다.");
        }

        // 재고 검사는 상품 행을 잠근 뒤에 한다(동시 출고로 재고가 음수가 되지 않게).
        inventoryService.lockProduct(request.getProductId());
        if (DEST_STORE.equals(destType)) {
            long available = availableQty(request.getProductId(), request.getWarehouseId());
            if (request.getQty() > available) {
                throw BusinessRuleException.badRequest("재고가 부족합니다. (출고 가능 " + available
                        + "개, 요청 " + request.getQty() + "개)");
            }
        } else {
            int storeQty = inventoryService.getStoreQty(request.getProductId(), request.getStoreId());
            if (request.getQty() > storeQty) {
                throw BusinessRuleException.badRequest("매장 재고가 부족합니다. (매장 재고 " + storeQty
                        + "개, 폐기 " + request.getQty() + "개)");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        FactStockOut stockOut = new FactStockOut();
        stockOut.setProductId(request.getProductId());
        stockOut.setWarehouseId(DEST_STORE.equals(destType) ? request.getWarehouseId() : null);
        stockOut.setQty(request.getQty());
        stockOut.setDestType(destType);
        stockOut.setStockOutDate(date);
        stockOut.setStoreId(request.getStoreId());
        stockOut.setReason(request.getReason() == null || request.getReason().isBlank() ? null : request.getReason().trim());
        stockOut.setCreatedAt(now);
        stockOut.setUpdatedAt(now);
        FactStockOut saved = stockOutRepo.save(stockOut);

        if (DEST_STORE.equals(destType)) {
            inventoryService.recordTxn(saved.getProductId(), saved.getWarehouseId(), "출고", -saved.getQty(),
                    InventoryService.INV_NORMAL, destType, String.valueOf(saved.getStockOutId()), now);
            inventoryService.recordTxnAt(saved.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(saved.getStoreId()), "입고", saved.getQty(),
                    InventoryService.INV_NORMAL, "매장입고", String.valueOf(saved.getStockOutId()), now);
        } else {
            inventoryService.recordTxnAt(saved.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(saved.getStoreId()), "출고", -saved.getQty(),
                    InventoryService.INV_NORMAL, destType, String.valueOf(saved.getStockOutId()), now);
        }
        inventoryService.syncStatus(saved.getProductId());
        log.info("[StockOut] {} 등록 stockOutId={} productId={} qty={}", destType, saved.getStockOutId(),
                saved.getProductId(), saved.getQty());
        return ResponseNames.fillOne(FactStockOutResponse.from(saved));
    }

    /** 잘못 입력한 매장·폐기 출고를 삭제한다. 수량은 반대 부호의 '조정' 거래로 원장에 되돌린다. */
    @Transactional
    public void delete(Long id) {
        FactStockOut stockOut = stockOutRepo.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("출고 내역을 찾을 수 없습니다: " + id));
        if (!MANUAL_TYPES.contains(stockOut.getDestType())) {
            throw BusinessRuleException.badRequest("배송·교환에서 자동으로 만들어진 출고는 삭제할 수 없습니다.");
        }
        inventoryService.lockProduct(stockOut.getProductId());
        boolean toStore = DEST_STORE.equals(stockOut.getDestType()) && stockOut.getStoreId() != null;
        // 폐기 출고는 매장 재고에서 빠졌으므로 삭제하면 매장 재고로 되돌린다. 매장이 없는 옛 폐기 건은 창고로 되돌린다.
        boolean disposalFromStore = DEST_DISPOSAL.equals(stockOut.getDestType()) && stockOut.getStoreId() != null;
        if (toStore) {
            int storeQty = inventoryService.getStoreQty(stockOut.getProductId(), stockOut.getStoreId());
            if (storeQty < stockOut.getQty()) {
                throw BusinessRuleException.badRequest("매장에서 이미 판매·폐기·출고된 수량이 있어 삭제할 수 없습니다. (매장 재고 "
                        + storeQty + "개, 출고 수량 " + stockOut.getQty() + "개)");
            }
        }
        LocalDateTime now = LocalDateTime.now();
        if (disposalFromStore) {
            inventoryService.recordTxnAt(stockOut.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(stockOut.getStoreId()), "조정", stockOut.getQty(),
                    InventoryService.INV_NORMAL, "출고취소", String.valueOf(id), now);
        } else {
            inventoryService.recordTxn(stockOut.getProductId(), stockOut.getWarehouseId(), "조정", stockOut.getQty(),
                    InventoryService.INV_NORMAL, "출고취소", String.valueOf(id), now);
        }
        if (toStore) {
            inventoryService.recordTxnAt(stockOut.getProductId(), InventoryService.LOC_STORE,
                    String.valueOf(stockOut.getStoreId()), "조정", -stockOut.getQty(),
                    InventoryService.INV_NORMAL, "출고취소", String.valueOf(id), now);
        }
        stockOutRepo.deleteById(id);
        inventoryService.syncStatus(stockOut.getProductId());
        log.info("[StockOut] 삭제 stockOutId={} productId={} qty={}", id, stockOut.getProductId(), stockOut.getQty());
    }

    /** 출고 가능 수량: 그 창고의 정상 재고에서 그 창고에 걸린 주문 예약을 뺀 수량 */
    private long availableQty(String productId, String warehouseId) {
        return Math.max(0, inventoryService.getAvailableQtyAt(productId, warehouseId));
    }
}
