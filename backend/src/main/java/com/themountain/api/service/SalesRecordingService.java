package com.themountain.api.service;

import com.themountain.api.entity.FactReturn;
import com.themountain.api.entity.FactSales;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactCostCalculationRepository;
import com.themountain.api.repository.FactDiscountRepository;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.FactSalesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.themountain.api.service.support.ChannelDefaults;

/**
 * 판매 실적(fact_sales) 기록의 공용 진입점. 자동·수동 구매확정, 교환 완료, 반품 환불이 같은 코드를 쓴다.
 * 호출하는 쪽이 이미 주문(반품은 반품 → 주문 순서)을 FOR UPDATE 로 잠근 트랜잭션 안에서만 부른다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesRecordingService {

    private static final String CHANNEL_ID = ChannelDefaults.ONLINE; // 자사몰 단일 채널

    private final FactSalesRepository salesRepository;
    private final FactSalesOrderRepository orderRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactCostCalculationRepository costCalculationRepository;
    private final FactDiscountRepository discountRepository;
    private final FactReturnRepository returnRepository;

    /**
     * 구매확정(교환완료 포함) 주문의 품목별 판매 실적을 기록한다. 이미 기록된 품목은 건너뛰므로 여러 번 불러도 안전하다.
     * 원가가 없는 품목은 보류하며, DeliveryScheduler 가 '구매확정' 상태인데 실적이 없는 주문을 다시 불러 보충한다.
     *
     * @return 새로 기록한 품목 수
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public int recordConfirmedOrder(String orderId) {
        FactSalesOrder order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return 0;
        int recorded = 0;
        List<FactSalesOrderItem> items = orderItemRepository.findByOrderId(orderId);
        // 품목별 프로모션·쿠폰 할인 합계를 주문 단위로 한 번에 읽는다. key = orderItemSeq + 유형
        Map<String, BigDecimal> discountSums = new HashMap<>();
        if (!items.isEmpty()) {
            List<Long> seqs = items.stream().map(FactSalesOrderItem::getOrderItemSeq).toList();
            for (Object[] row : discountRepository.sumByOrderItemSeqInAndTypes(seqs,
                    List.of(OrderDiscountService.PROMOTION_TYPE, OrderDiscountService.COUPON_TYPE))) {
                discountSums.put(row[0] + "|" + row[1], (BigDecimal) row[2]);
            }
        }
        LocalDate today = LocalDate.now();
        for (FactSalesOrderItem item : items) {
            if (salesRepository.existsBySourceOrderItemSeq(item.getOrderItemSeq())) continue;
            var cost = costCalculationRepository
                    .findFirstByProductIdAndCostDateLessThanEqualOrderByCostDateDescCostIdDesc(item.getProductId(), today);
            if (cost.isEmpty()) {
                log.warn("[SalesRecording] 원가 없음 → 기록 보류 orderId={} orderItemSeq={} productId={}",
                        orderId, item.getOrderItemSeq(), item.getProductId());
                continue;
            }

            // 이미 반품이 끝난 수량은 판매로 잡지 않는다(일부 반품 뒤 구매확정되는 경우). 금액·할인은 남은 수량 비율로 줄인다.
            int soldQty = (int) Math.max(0L, item.getQty() - returnRepository.sumFinishedQtyByOrderItemSeq(item.getOrderItemSeq()));
            if (soldQty <= 0) continue;
            BigDecimal soldRatio = soldQty == item.getQty() ? BigDecimal.ONE
                    : BigDecimal.valueOf(soldQty).divide(BigDecimal.valueOf(item.getQty()), 10, RoundingMode.HALF_UP);

            // totalCost 는 상품 1개당 원가라서 매출액(품목 합계)과 맞추려면 수량을 곱한다.
            BigDecimal costAmount = cost.get().getTotalCost().multiply(BigDecimal.valueOf(soldQty));
            FactSales sales = new FactSales();
            sales.setProductId(item.getProductId());
            sales.setChannelId(CHANNEL_ID);
            sales.setCustomerId(order.getCustomerId());
            sales.setSaleDate(today);
            sales.setQty(soldQty);
            sales.setSalesAmount(scaled(item.getAmount(), soldRatio));
            sales.setDiscountAmount(scaled(discountSums.getOrDefault(item.getOrderItemSeq() + "|" + OrderDiscountService.PROMOTION_TYPE, BigDecimal.ZERO), soldRatio));
            sales.setCouponAmount(scaled(discountSums.getOrDefault(item.getOrderItemSeq() + "|" + OrderDiscountService.COUPON_TYPE, BigDecimal.ZERO), soldRatio));
            sales.setCostAmount(costAmount);
            sales.setSourceOrderItemSeq(item.getOrderItemSeq());
            salesRepository.save(sales);
            recorded++;
            log.info("[SalesRecording] 판매 실적 기록 orderId={} orderItemSeq={} productId={} qty={} amount={} cost={}",
                    orderId, item.getOrderItemSeq(), item.getProductId(), soldQty, sales.getSalesAmount(), costAmount);
        }
        return recorded;
    }

    private static BigDecimal scaled(BigDecimal value, BigDecimal ratio) {
        if (value == null || ratio.compareTo(BigDecimal.ONE) == 0) return value;
        return value.multiply(ratio).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 교환으로 품목이 둘로 갈라질 때, 이미 기록된 원 판매 실적에서 교환된 수량 몫을 덜어 낸다.
     * (교환된 몫은 새 품목이 다음 기록 때 새 상품의 판매 실적으로 잡힌다.) 원 실적이 없으면 아무것도 하지 않는다.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void releaseSplitQty(Long orderItemSeq, int splitQty) {
        FactSales original = salesRepository.findFirstBySourceOrderItemSeqAndSourceReturnIdIsNull(orderItemSeq).orElse(null);
        if (original == null || original.getQty() == null || original.getQty() <= splitQty) return;
        BigDecimal ratio = BigDecimal.valueOf(splitQty).divide(BigDecimal.valueOf(original.getQty()), 10, RoundingMode.HALF_UP);
        original.setSalesAmount(original.getSalesAmount().subtract(original.getSalesAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP)));
        original.setCostAmount(original.getCostAmount().subtract(original.getCostAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP)));
        original.setDiscountAmount(original.getDiscountAmount().subtract(original.getDiscountAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP)));
        original.setCouponAmount(original.getCouponAmount().subtract(original.getCouponAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP)));
        original.setQty(original.getQty() - splitQty);
        salesRepository.save(original);
        log.info("[SalesRecording] 교환 분할로 원 판매 실적 축소 orderItemSeq={} splitQty={}", orderItemSeq, splitQty);
    }

    /**
     * 반품 환불이 확정될 때 원 판매 실적을 반품 수량 비율만큼 차감하는 음수 행을 추가한다.
     * 원 판매 실적이 없으면(구매확정 전이라 기록된 매출이 없음) 차감하지 않는다.
     * sourceReturnId 존재 검사로 멱등하며, 호출하는 쪽이 반품 행을 먼저 잠근 상태여야 한다.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordReturnDeduction(FactReturn ret) {
        if (salesRepository.existsBySourceReturnId(ret.getReturnId())) return;
        FactSales original = salesRepository.findFirstBySourceOrderItemSeqAndSourceReturnIdIsNull(ret.getOrderItemSeq())
                .orElse(null);
        if (original == null || original.getQty() == null || original.getQty() <= 0) {
            log.info("[SalesRecording] 원 판매 실적 없음 → 반품 차감 생략 returnId={}", ret.getReturnId());
            return;
        }

        // 이미 차감된 수량을 뺀 남은 판매 수량(순수량·순금액·순원가) 안에서만 차감한다.
        Object[] net = salesRepository.netByOrderItemSeq(ret.getOrderItemSeq()).get(0);
        int remainingQty = ((Number) net[0]).intValue();
        BigDecimal remainingAmount = (BigDecimal) net[1];
        BigDecimal remainingCost = (BigDecimal) net[2];
        BigDecimal remainingDiscount = (BigDecimal) net[3];
        BigDecimal remainingCoupon = (BigDecimal) net[4];
        int deductQty = Math.min(ret.getQty(), remainingQty);
        if (deductQty <= 0) {
            log.warn("[SalesRecording] 차감할 판매 수량 없음 returnId={} orderItemSeq={}", ret.getReturnId(), ret.getOrderItemSeq());
            return;
        }

        BigDecimal deductAmount;
        BigDecimal deductCost;
        BigDecimal deductDiscount;
        BigDecimal deductCoupon;
        if (deductQty == remainingQty) {
            // 남은 수량을 모두 되돌리면 반올림 잔차 없이 순합계를 0으로 맞춘다.
            deductAmount = remainingAmount;
            deductCost = remainingCost;
            deductDiscount = remainingDiscount;
            deductCoupon = remainingCoupon;
        } else {
            BigDecimal ratio = BigDecimal.valueOf(deductQty).divide(BigDecimal.valueOf(original.getQty()), 10, RoundingMode.HALF_UP);
            deductAmount = original.getSalesAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP);
            deductCost = original.getCostAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP);
            deductDiscount = original.getDiscountAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP);
            deductCoupon = original.getCouponAmount().multiply(ratio).setScale(0, RoundingMode.HALF_UP);
        }

        FactSales deduction = new FactSales();
        deduction.setProductId(original.getProductId());
        deduction.setChannelId(original.getChannelId());
        deduction.setStoreId(original.getStoreId());
        deduction.setCustomerId(original.getCustomerId());
        deduction.setSaleDate(LocalDate.now()); // 반품 완료일
        deduction.setQty(-deductQty);
        deduction.setSalesAmount(deductAmount.negate());
        deduction.setCostAmount(deductCost.negate());
        deduction.setDiscountAmount(deductDiscount.negate());
        deduction.setCouponAmount(deductCoupon.negate());
        deduction.setSourceOrderItemSeq(ret.getOrderItemSeq());
        deduction.setSourceReturnId(ret.getReturnId());
        salesRepository.save(deduction);
        log.info("[SalesRecording] 반품 차감 returnId={} orderItemSeq={} qty={} amount={} cost={}",
                ret.getReturnId(), ret.getOrderItemSeq(), -deductQty, deductAmount.negate(), deductCost.negate());
    }
}
