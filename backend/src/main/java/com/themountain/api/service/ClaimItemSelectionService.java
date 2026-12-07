package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 취소·반품·교환 요청에서 주문에 포함된 상품을 선택하는 공통 조회 규칙. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimItemSelectionService {

    /** 반품·교환 신청 한 줄: 주문 상품 순번과 신청 수량. */
    public record ClaimLine(Long orderItemSeq, int qty) {
    }

    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactReturnRepository returnRepository;
    private final FactExchangeRepository exchangeRepository;

    /** 품목에서 아직 반품·교환을 신청할 수 있는 남은 수량 = 주문 수량 − 접수된 반품 − 진행 중 교환. */
    public int claimableQty(FactSalesOrderItem item) {
        long used = returnRepository.sumQtyByOrderItemSeq(item.getOrderItemSeq())
                + exchangeRepository.sumPendingQtyByOrderItemSeq(item.getOrderItemSeq());
        return (int) Math.max(0L, item.getQty() - used);
    }

    /** 여러 품목의 신청 가능 수량을 쿼리 2번으로 한꺼번에 구한다(품목 순번 → 남은 수량). */
    public Map<Long, Integer> claimableQtyBySeq(Collection<FactSalesOrderItem> items) {
        Collection<Long> seqs = items.stream().map(FactSalesOrderItem::getOrderItemSeq).toList();
        Map<Long, Long> returned = returnedQtyBySeq(seqs);
        Map<Long, Long> pending = pendingExchangeQtyBySeq(seqs);
        Map<Long, Integer> result = new HashMap<>();
        for (FactSalesOrderItem item : items) {
            Long seq = item.getOrderItemSeq();
            result.put(seq, claimableQty(item, returned.getOrDefault(seq, 0L), pending.getOrDefault(seq, 0L)));
        }
        return result;
    }

    /** 미리 구한 반품·교환 수량으로 신청 가능 수량을 계산한다. */
    public int claimableQty(FactSalesOrderItem item, long returnedQty, long pendingExchangeQty) {
        return (int) Math.max(0L, item.getQty() - (returnedQty + pendingExchangeQty));
    }

    /** 품목별 접수된 반품 수량 합계(상태 무관). 없는 품목은 맵에 없다. */
    public Map<Long, Long> returnedQtyBySeq(Collection<Long> seqs) {
        return toQtyMap(seqs.isEmpty() ? List.of() : returnRepository.sumQtyGroupedByOrderItemSeq(seqs));
    }

    /** 품목별 진행 중 교환 수량 합계. 없는 품목은 맵에 없다. */
    public Map<Long, Long> pendingExchangeQtyBySeq(Collection<Long> seqs) {
        return toQtyMap(seqs.isEmpty() ? List.of() : exchangeRepository.sumPendingQtyGroupedByOrderItemSeq(seqs));
    }

    private static Map<Long, Long> toQtyMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return map;
    }

    /**
     * 반품·교환 대상 품목과 수량. 품목을 비워 보내면 남은 수량이 있는 전체 품목, 수량을 비우면 그 품목의 남은 수량 전부이다.
     * 직접 고른 품목에 남은 수량이 없거나 신청 수량이 남은 수량을 넘으면 400.
     */
    public List<ClaimLine> getClaimLines(String orderId, List<Long> requestedSeqs, Map<Long, Integer> quantities) {
        boolean explicit = requestedSeqs != null && !requestedSeqs.isEmpty();
        List<ClaimLine> lines = new ArrayList<>();
        for (Long seq : getTargetItemSeqs(orderId, requestedSeqs)) {
            FactSalesOrderItem item = orderItemRepository.findById(seq)
                    .orElseThrow(() -> BusinessRuleException.notFound("주문 상품을 찾을 수 없습니다."));
            int remaining = claimableQty(item);
            if (remaining <= 0) {
                if (explicit) {
                    throw BusinessRuleException.badRequest("이미 반품·교환이 접수된 상품입니다: " + item.getProductName());
                }
                continue;
            }
            Integer requested = quantities == null ? null : quantities.get(seq);
            int qty = requested == null ? remaining : requested;
            if (qty < 1 || qty > remaining) {
                throw BusinessRuleException.badRequest("신청 수량은 1개 이상, 남은 수량(" + remaining + "개) 이하여야 합니다: "
                        + item.getProductName());
            }
            lines.add(new ClaimLine(seq, qty));
        }
        if (lines.isEmpty()) {
            throw BusinessRuleException.badRequest("반품·교환할 수 있는 상품이 없습니다.");
        }
        return lines;
    }

    private List<Long> getTargetItemSeqs(String orderId, List<Long> requestedSeqs) {
        List<Long> validSeqs = orderItemRepository.findByOrderId(orderId).stream()
                .map(FactSalesOrderItem::getOrderItemSeq)
                .toList();
        if (requestedSeqs == null || requestedSeqs.isEmpty()) return validSeqs;
        if (requestedSeqs.stream().anyMatch(seq -> !validSeqs.contains(seq))) {
            throw BusinessRuleException.badRequest("선택한 상품 중 해당 주문에 포함되지 않은 상품이 있습니다.");
        }
        return requestedSeqs.stream().distinct().toList();
    }
}