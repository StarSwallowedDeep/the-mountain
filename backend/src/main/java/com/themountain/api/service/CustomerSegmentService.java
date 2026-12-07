package com.themountain.api.service;

import com.themountain.api.dto.report.CustomerSegmentCalcResponse;
import com.themountain.api.entity.MartCustomerSegment;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.MartCustomerSegmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * RFM 고객 세그먼트(mart_customer_segment) 전체 재계산. 세그먼트: VIP / 단골 / 잠재 / 이탈위험 / 신규.
 * 고객마다 별도 트랜잭션으로 처리해 한 고객의 실패가 전체 재계산을 롤백시키지 않는다. 고객당 한 행이라 기존 행을 갱신한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerSegmentService {

    private final FactSalesOrderRepository orderRepository;
    private final MartCustomerSegmentRepository segmentRepository;
    private final TransactionTemplate transactionTemplate;

    public CustomerSegmentCalcResponse calculate() {
        LocalDateTime now = LocalDateTime.now();
        List<String> customerIds = orderRepository.findAllActiveCustomerIds();
        Map<String, Integer> segmentCounts = new TreeMap<>();
        int processed = 0;
        int failed = 0;

        for (String customerId : customerIds) {
            try {
                String segment = transactionTemplate.execute(status -> refreshSegment(customerId, now));
                segmentCounts.merge(segment, 1, Integer::sum);
                processed++;
            } catch (RuntimeException e) {
                failed++;
                log.warn("[CustomerSegment] 세그먼트 계산 실패 - 고객 {}: {}", customerId, e.getMessage());
            }
        }
        log.info("[CustomerSegment] RFM 세그먼트 재계산 완료: {}명 처리, {}명 실패", processed, failed);
        return new CustomerSegmentCalcResponse(processed, failed, segmentCounts);
    }

    private String refreshSegment(String customerId, LocalDateTime now) {
        LocalDateTime lastOrderDate = orderRepository.findLastOrderDate(customerId);
        long frequency = orderRepository.countOrdersByCustomer(customerId);
        BigDecimal avgValue = orderRepository.avgNetOrderValueByCustomer(customerId);

        String segment = calcSegment(lastOrderDate, frequency, avgValue, now);

        MartCustomerSegment seg = segmentRepository.findByCustomerId(customerId).orElseGet(() -> {
            MartCustomerSegment created = new MartCustomerSegment();
            created.setCustomerId(customerId);
            return created;
        });
        seg.setRfmSegment(segment);
        seg.setLastPurchaseDate(lastOrderDate != null ? lastOrderDate.toLocalDate() : null);
        seg.setPurchaseFrequency((int) frequency);
        seg.setAvgOrderValue(avgValue);
        segmentRepository.save(seg);
        return segment;
    }

    private String calcSegment(LocalDateTime lastOrderDate, long frequency, BigDecimal avgValue, LocalDateTime now) {
        if (lastOrderDate == null) return "신규";

        long daysSinceLastOrder = Duration.between(lastOrderDate, now).toDays();

        // VIP: 90일 이내 구매 + 5회 이상 + 평균 15만 이상
        if (daysSinceLastOrder <= 90 && frequency >= 5 && avgValue.compareTo(new BigDecimal("150000")) >= 0) return "VIP";
        // 단골: 180일 이내 구매 + 3회 이상
        if (daysSinceLastOrder <= 180 && frequency >= 3) return "단골";
        // 이탈위험: 180일 초과 구매 없음 + 구매 이력 있음
        if (daysSinceLastOrder > 180 && frequency >= 1) return "이탈위험";
        // 잠재: 1~2회 구매
        if (frequency <= 2 && daysSinceLastOrder <= 180) return "잠재";
        return "신규";
    }
}