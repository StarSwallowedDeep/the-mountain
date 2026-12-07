package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.DimWarehouse;
import com.themountain.api.entity.FactInventoryTransaction;
import com.themountain.api.entity.FactInventoryReservation;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimWarehouseRepository;
import com.themountain.api.repository.FactStockOutRepository;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.repository.FactInventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import com.themountain.api.entity.FactStockOut;

/**
 * 재고 계산·판매 상태 관리.
 * 재고 수량 = 재고 원장(fact_inventory_transaction)의 합계. dim_product 한 행이 SKU(스타일·색상·사이즈)이므로
 * product_id 단위가 곧 SKU 단위다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    public static final String PRODUCT_ON_SALE = "판매중";
    public static final String PRODUCT_SOLD_OUT = "품절";
    public static final String PRODUCT_DISCONTINUED = "단종";
    public static final String PRODUCT_COMING = "입고예정";

    public static final String LOC_WAREHOUSE = "창고";
    public static final String LOC_STORE = "매장";

    public static final String INV_NORMAL = "정상";
    public static final String INV_RETURN = "반품";

    private final DimProductRepository productRepo;
    private final FactInventoryTransactionRepository txnRepo;
    private final FactInventoryReservationRepository reservationRepo;
    private final DimWarehouseRepository warehouseRepo;
    private final FactStockOutRepository stockOutRepo;

    /** 판매용 창고 ID를 출고 우선순위(작은 수 먼저, 같으면 창고 ID 순)로 돌려준다. 판매용 여부가 비어 있는 기존 창고는 판매용으로 본다. */
    @Transactional(readOnly = true)
    public List<String> sellableWarehouseIds() {
        return warehouseRepo.findAll().stream()
                .filter(w -> "Y".equals(w.getSellableYn()))
                .sorted(Comparator.comparing(DimWarehouse::getShipPriority, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(DimWarehouse::getWarehouseId))
                .map(DimWarehouse::getWarehouseId)
                .toList();
    }

    /** 판매용 창고 정상 재고 합계(예약 제외 전 실물). 판매용 창고가 없으면 0 */
    @Transactional(readOnly = true)
    public int getSellableQty(String productId) {
        long total = 0;
        for (String warehouseId : sellableWarehouseIds()) {
            Long sum = txnRepo.sumSellableQty(productId, warehouseId);
            total += sum == null ? 0 : sum;
        }
        return (int) total;
    }

    /** 판매용 창고들에 걸린 활성 예약 수량 */
    @Transactional(readOnly = true)
    public long getActiveReservedQty(String productId) {
        List<String> ids = sellableWarehouseIds();
        if (ids.isEmpty()) return 0L;
        Long sum = reservationRepo.sumActiveQtyInWarehouses(productId, ids);
        return sum == null ? 0L : sum;
    }

    /** 판매 가능 수량 = 판매용 창고 정상 재고 합계 - 활성 예약. 쇼핑몰 상태·주문 검증·어드민 표시가 모두 이 값을 쓴다. */
    @Transactional(readOnly = true)
    public long getAvailableQty(String productId) {
        return getSellableQty(productId) - getActiveReservedQty(productId);
    }

    /** 한 창고에 걸린 활성 예약 수량 */
    @Transactional(readOnly = true)
    public long getReservedQtyAt(String productId, String warehouseId) {
        Long reserved = reservationRepo.sumActiveQtyByProductAndWarehouse(productId, warehouseId);
        return reserved == null ? 0L : reserved;
    }

    /** 한 창고에서 지금 내줄 수 있는 수량 = 그 창고 정상 재고 - 그 창고에 걸린 활성 예약 (음수 가능) */
    @Transactional(readOnly = true)
    public long getAvailableQtyAt(String productId, String warehouseId) {
        Long sum = txnRepo.sumSellableQty(productId, warehouseId);
        return (sum == null ? 0L : sum) - getReservedQtyAt(productId, warehouseId);
    }

    /** 출고 우선순위 순으로 수량 전부를 내줄 수 있는 첫 판매용 창고. 없으면 null(분할 출고 없음) */
    @Transactional(readOnly = true)
    public String allocateWarehouse(String productId, int qty) {
        for (String warehouseId : sellableWarehouseIds()) {
            if (getAvailableQtyAt(productId, warehouseId) >= qty) return warehouseId;
        }
        return null;
    }

    /** 원 출고 창고(배송·교환 출고 기록)를 돌려준다. 기록이 없는 옛 주문은 첫 판매용 창고로 대신한다. */
    @Transactional(readOnly = true)
    public String returnWarehouseId(String orderId, String productId) {
        return stockOutRepo.findFirstByOrderIdAndProductIdAndWarehouseIdIsNotNullOrderByStockOutIdDesc(orderId, productId)
                .map(FactStockOut::getWarehouseId)
                .orElseGet(this::fallbackWarehouseId);
    }

    /** 출고 기록이 없을 때 쓰는 창고: 첫 판매용 창고, 없으면 창고 ID가 가장 앞선 창고 */
    @Transactional(readOnly = true)
    public String fallbackWarehouseId() {
        List<String> ids = sellableWarehouseIds();
        if (!ids.isEmpty()) return ids.get(0);
        return warehouseRepo.findAll().stream().map(DimWarehouse::getWarehouseId).sorted().findFirst()
                .orElseThrow(() -> BusinessRuleException.badRequest("등록된 창고가 없습니다."));
    }

    /** 상품별 판매 가능 재고 맵 (어드민 표시용) */
    @Transactional(readOnly = true)
    public Map<String, Long> getSellableQtyMap() {
        List<String> ids = sellableWarehouseIds();
        Map<String, Long> map = new HashMap<>();
        if (ids.isEmpty()) return map;
        Map<String, Long> reservedByProduct = new HashMap<>();
        for (Object[] row : reservationRepo.sumActiveQtyGroupByProductInWarehouses(ids)) {
            reservedByProduct.put((String) row[0], ((Number) row[1]).longValue());
        }
        Map<String, Long> physicalByProduct = new HashMap<>();
        for (String warehouseId : ids) {
            for (Object[] row : txnRepo.sumSellableQtyByProduct(warehouseId)) {
                physicalByProduct.merge((String) row[0], ((Number) row[1]).longValue(), Long::sum);
            }
        }
        physicalByProduct.forEach((productId, physicalQty) ->
                map.put(productId, Math.max(0L, physicalQty - reservedByProduct.getOrDefault(productId, 0L))));
        return map;
    }

    /** 상품 행 잠금 */
    @Transactional
    public DimProduct lockProduct(String productId) {
        return productRepo.findByIdForUpdate(productId)
                .orElseThrow(() -> BusinessRuleException.notFound("상품을 찾을 수 없습니다: " + productId));
    }

    /**
     * 결제 완료 주문의 수량을 예약한다. 상품 행을 product_id 순으로 잠근 뒤
     * 실물 재고 - 활성 예약 수량을 검증하므로 동시 주문의 초과 판매를 막는다.
     * 호출자는 주문/결제 생성과 같은 트랜잭션 안에서 실행해야 한다.
     */
    @Transactional
    public void reserveStock(String orderId, Map<String, Integer> required, LocalDateTime now) {
        Map<String, DimProduct> lockedProducts = new TreeMap<>();
        Map<String, String> allocated = new HashMap<>();
        for (Map.Entry<String, Integer> entry : new TreeMap<>(required).entrySet()) {
            DimProduct product;
            try {
                product = lockProduct(entry.getKey());
            } catch (BusinessRuleException ex) {
                throw BusinessRuleException.badRequest("존재하지 않는 상품이 장바구니에 있습니다: " + entry.getKey());
            }
            String label = optionLabel(product);
            String status = product.getStatusCode();
            if (PRODUCT_DISCONTINUED.equals(status)) {
                throw BusinessRuleException.badRequest("판매가 중단된 상품입니다: " + label);
            }
            if (PRODUCT_COMING.equals(status)) {
                throw BusinessRuleException.badRequest("아직 판매 전인 상품입니다: " + label);
            }
            long availableQty = getAvailableQty(entry.getKey());
            if (availableQty <= 0) {
                log.warn("[Inventory] 예약 실패(품절) orderId={} productId={} 요청={}", orderId, entry.getKey(), entry.getValue());
                throw BusinessRuleException.badRequest(noStockMessage(label));
            }
            if (availableQty < entry.getValue()) {
                log.warn("[Inventory] 예약 실패(재고부족) orderId={} productId={} 요청={} 가용={}", orderId, entry.getKey(), entry.getValue(), availableQty);
                throw BusinessRuleException.badRequest("재고가 부족합니다: " + label + " (판매 가능 " + availableQty + "개)");
            }
            // 분할 출고는 없으므로 한 창고가 요청 수량 전부를 내줄 수 있어야 한다. 우선순위가 높은 창고부터 본다.
            String warehouseId = allocateWarehouse(entry.getKey(), entry.getValue());
            if (warehouseId == null) {
                log.warn("[Inventory] 예약 실패(창고 분산) orderId={} productId={} 요청={} 가용={}", orderId, entry.getKey(), entry.getValue(), availableQty);
                throw BusinessRuleException.badRequest("재고가 부족합니다: " + label + " (한 창고에서 출고할 수 있는 수량이 부족합니다)");
            }
            allocated.put(entry.getKey(), warehouseId);
            lockedProducts.put(entry.getKey(), product);
        }

        // 검증이 모두 끝난 후 예약행을 생성한다. 동일 주문·SKU 중복 예약도 방지한다.
        for (Map.Entry<String, Integer> entry : new TreeMap<>(required).entrySet()) {
            if (reservationRepo.findByOrderIdAndProductIdAndStatus(
                    orderId, entry.getKey(), FactInventoryReservation.ACTIVE).isPresent()) {
                continue;
            }
            FactInventoryReservation reservation = new FactInventoryReservation();
            reservation.setOrderId(orderId);
            reservation.setProductId(entry.getKey());
            reservation.setWarehouseId(allocated.get(entry.getKey()));
            reservation.setQty(entry.getValue());
            reservation.setStatus(FactInventoryReservation.ACTIVE);
            reservation.setCreatedAt(now);
            reservation.setUpdatedAt(now);
            reservationRepo.save(reservation);
        }
        log.info("[Inventory] 재고 예약 orderId={} skus={}", orderId, required);

        // 예약을 반영해 판매 가능 상태를 갱신한다.
        for (String productId : lockedProducts.keySet()) {
            syncStatus(productId);
        }
    }

    /** 배송 시작 시 활성 예약을 소비하고 예약했던 창고 ID를 돌려준다(예약이 없으면 null). 실물 출고 원장은 별도로 기록한다. */
    @Transactional
    public String consumeReservation(String orderId, String productId, LocalDateTime now) {
        return reservationRepo.findByOrderIdAndProductIdAndStatus(
                orderId, productId, FactInventoryReservation.ACTIVE).map(reservation -> {
            reservation.setStatus(FactInventoryReservation.CONSUMED);
            reservation.setUpdatedAt(now);
            reservationRepo.save(reservation);
            return reservation.getWarehouseId();
        }).orElse(null);
    }

    /** 배송 전 주문 취소 시 예약만 해제한다. 실물 재고 원장은 변경하지 않는다. */
    @Transactional
    public void releaseReservations(String orderId, LocalDateTime now) {
        List<FactInventoryReservation> reservations = reservationRepo.findByOrderIdAndStatus(
                orderId, FactInventoryReservation.ACTIVE);
        for (FactInventoryReservation reservation : reservations) {
            reservation.setStatus(FactInventoryReservation.RELEASED);
            reservation.setUpdatedAt(now);
            reservationRepo.save(reservation);
        }
        if (!reservations.isEmpty()) {
            log.info("[Inventory] 예약 해제 orderId={} count={}", orderId, reservations.size());
        }
        reservations.stream().map(FactInventoryReservation::getProductId).distinct()
                .forEach(this::syncStatus);
    }

    /** 창고 위치의 원장에 한 줄 기록 (qty는 증감, 음수 가능) */
    @Transactional
    public FactInventoryTransaction recordTxn(String productId, String warehouseId, String txnType, int qty,
                                              String statusCode, String refType, String refId, LocalDateTime now) {
        return recordTxnAt(productId, LOC_WAREHOUSE, warehouseId, txnType, qty, statusCode, refType, refId, now);
    }

    /** 매장 재고의 정상 수량(오프라인 매장 재고). 원장이 비어 있으면 0 */
    @Transactional(readOnly = true)
    public int getStoreQty(String productId, Long storeId) {
        Long sum = txnRepo.sumQtyAtLocation(productId, LOC_STORE, String.valueOf(storeId));
        return sum == null ? 0 : sum.intValue();
    }

    /** 위치(창고 또는 매장)를 지정해 원장에 한 줄 기록 (qty는 증감, 음수 가능) */
    @Transactional
    public FactInventoryTransaction recordTxnAt(String productId, String locationType, String locationId,
                                                String txnType, int qty, String statusCode, String refType,
                                                String refId, LocalDateTime now) {
        FactInventoryTransaction t = new FactInventoryTransaction();
        t.setProductId(productId);
        t.setLocationType(locationType);
        t.setLocationId(locationId);
        t.setTxnType(txnType);
        t.setQty(qty);
        t.setStatusCode(statusCode);
        t.setRefType(refType);
        t.setRefId(refId);
        t.setTxnDate(now);
        t.setCreatedAt(now);
        t.setUpdatedAt(now);
        return txnRepo.save(t);
    }

    /**
     * 재고에 맞춰 판매 상태를 맞춘다.
     * - 단종은 수동 상태라 건드리지 않는다.
     * - 판매중 ↔ 품절은 재고로 자동 전환, 입고예정은 재고가 생기면 판매중이 된다.
     * - 상태가 비어 있는 기존 상품: 원장 기록이 전혀 없으면 입고예정, 있으면 재고로 판단한다.
     */
    @Transactional
    public void syncStatus(String productId) {
        DimProduct p = productRepo.findByIdForUpdate(productId).orElse(null);
        if (p == null) return;
        String cur = p.getStatusCode();
        if (PRODUCT_DISCONTINUED.equals(cur)) return;

        long qty = getAvailableQty(productId);
        String next;
        if (cur == null && !txnRepo.existsByProductId(productId)) {
            next = PRODUCT_COMING;
        } else if (PRODUCT_COMING.equals(cur) && qty <= 0) {
            next = PRODUCT_COMING;
        } else {
            next = qty > 0 ? PRODUCT_ON_SALE : PRODUCT_SOLD_OUT;
        }
        if (!next.equals(cur)) {
            log.info("[Inventory] 판매상태 변경 productId={} {} -> {} (가용 {})", productId, cur, next, qty);
            p.setStatusCode(next);
            p.setUpdatedAt(LocalDateTime.now());
            productRepo.save(p);
        }
    }

    /** 판매용 창고가 하나도 없으면 주문을 막고 안내한다. 있으면 품절. */
    private String noStockMessage(String label) {
        if (sellableWarehouseIds().isEmpty()) {
            return "현재 판매용 창고가 없어 주문할 수 없습니다. 관리자에게 문의해 주세요.";
        }
        return "품절된 상품입니다: " + label;
    }

    private String optionLabel(DimProduct p) {
        StringBuilder sb = new StringBuilder(p.getProductName());
        if (p.getColor() != null && !p.getColor().isBlank()) sb.append(" / ").append(p.getColor());
        if (p.getSize() != null && !p.getSize().isBlank()) sb.append(" / ").append(p.getSize());
        return sb.toString();
    }
}
