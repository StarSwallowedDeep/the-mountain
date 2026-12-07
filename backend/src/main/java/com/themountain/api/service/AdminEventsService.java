package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.promotion.CouponTargetCustomerResponse;
import com.themountain.api.dto.promotion.EventSalesAggregateResponse;
import com.themountain.api.dto.promotion.IssueCouponRequest;
import com.themountain.api.dto.promotion.IssueCouponResponse;
import com.themountain.api.entity.DimCoupon;
import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.DimEvent;
import com.themountain.api.entity.DimPromotionProduct;
import com.themountain.api.entity.FactCustomerCoupon;
import com.themountain.api.entity.MartCustomerSegment;
import com.themountain.api.entity.MartEventSales;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.DimEventRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimPromotionProductRepository;
import com.themountain.api.repository.FactCustomerCouponRepository;
import com.themountain.api.repository.FactSalesRepository;
import com.themountain.api.repository.MartCustomerSegmentRepository;
import com.themountain.api.repository.MartEventSalesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.repository.DimCategoryRepository;

/** 이벤트 고객 검색, 쿠폰 발급, 이벤트 매출 집계를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminEventsService {
    private final DimCouponRepository couponRepository;
    private final DimEventRepository eventRepository;
    private final DimCustomerRepository customerRepository;
    private final FactCustomerCouponRepository customerCouponRepository;
    private final MartCustomerSegmentRepository segmentRepository;
    private final FactSalesRepository salesRepository;
    private final MartEventSalesRepository eventSalesRepository;
    private final DimPromotionProductRepository promotionProductRepository;
    private final DimProductRepository productRepository;
    private final DimCategoryRepository categoryRepository;

    public List<CouponTargetCustomerResponse> searchCustomers(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw BusinessRuleException.badRequest("검색어를 입력해 주세요.");
        }
        if (keyword.trim().length() > 100) {
            throw BusinessRuleException.badRequest("검색어는 100자 이하로 입력해 주세요.");
        }

        return customerRepository.searchActiveCustomers(keyword.trim(), PageRequest.of(0, 20)).stream()
                .map(customer -> new CouponTargetCustomerResponse(
                        customer.getCustomerId(), customer.getName(), customer.getGrade()))
                .toList();
    }

    @Transactional
    public IssueCouponResponse issueCoupon(Long couponId, IssueCouponRequest body) {
        DimCoupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> BusinessRuleException.notFound("쿠폰을 찾을 수 없습니다."));

        if (LocalDate.now().isAfter(coupon.getValidTo())) {
            throw BusinessRuleException.badRequest("만료된 쿠폰입니다.");
        }

        String targetType = body.getTargetType();
        if (targetType == null || targetType.isBlank()) {
            throw BusinessRuleException.badRequest("쿠폰 발급 대상을 선택해 주세요.");
        }
        String targetValue = body.getTargetValue();
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<DimCustomer> targets;
        switch (targetType) {
            case "ALL" -> targets = customerRepository.findAllActiveCustomers();
            case "GRADE" -> {
                if (targetValue == null || targetValue.isBlank()) {
                    throw BusinessRuleException.badRequest("고객 등급을 선택해 주세요.");
                }
                targets = customerRepository.findActiveCustomersByGrade(targetValue);
            }
            case "SEGMENT" -> {
                if (targetValue == null || targetValue.isBlank()) {
                    throw BusinessRuleException.badRequest("고객 세그먼트를 선택해 주세요.");
                }
                targets = customerRepository.findAllById(
                        segmentRepository.findByRfmSegment(targetValue).stream()
                                .map(MartCustomerSegment::getCustomerId)
                                .toList());
            }
            case "CUSTOMER" -> {
                if (targetValue == null || targetValue.isBlank()) {
                    throw BusinessRuleException.badRequest("쿠폰을 발급할 고객을 선택해 주세요.");
                }
                DimCustomer customer = customerRepository.findById(targetValue.trim()).orElse(null);
                if (customer == null || "GUEST".equals(customer.getCustomerId())
                        || (customer.getWithdrawalCd() != null && !customer.getWithdrawalCd().isBlank())) {
                    throw BusinessRuleException.badRequest("발급 가능한 회원을 찾을 수 없습니다.");
                }
                targets = List.of(customer);
            }
            default -> throw BusinessRuleException.badRequest("지원하지 않는 쿠폰 발급 대상입니다.");
        }

        // 모든 발급 대상에서 GUEST와 탈퇴 회원 제외
        targets = targets.stream()
                .filter(customer -> customer != null)
                .filter(customer -> !"GUEST".equals(customer.getCustomerId()))
                .filter(customer -> customer.getWithdrawalCd() == null || customer.getWithdrawalCd().isBlank())
                .toList();
        if (targets.isEmpty()) {
            throw BusinessRuleException.badRequest("발급 대상 고객이 없습니다. 대상 조건을 확인해 주세요.");
        }

        int issued = 0;
        int skipped = 0;

        for (DimCustomer customer : targets) {
            // 이미 발급된 고객은 중복 발급하지 않는다.
            if (customerCouponRepository.findByCustomerIdAndCouponId(customer.getCustomerId(), couponId).isPresent()) {
                skipped++;
                continue;
            }

            FactCustomerCoupon cc = new FactCustomerCoupon();
            cc.setCustomerId(customer.getCustomerId());
            cc.setCouponId(couponId);
            cc.setIssuedDate(today);
            cc.setUsed("N");
            cc.setCreatedAt(now);
            cc.setUpdatedAt(now);
            customerCouponRepository.save(cc);
            issued++;
        }

        // 발급 수 업데이트
        coupon.setIssueCount(coupon.getIssueCount() + issued);
        coupon.setUpdatedAt(now);
        couponRepository.save(coupon);

        return new IssueCouponResponse(issued, skipped, targetType);
    }

    /**
     * 이벤트 매출(mart_event_sales)을 상품·채널별로 다시 집계한다(수동 버튼과 새벽 스케줄러가 같이 쓴다).
     * - 기간: 시작일 ~ min(종료일, 오늘). 시작 전 이벤트는 집계 행을 비운다.
     * - 대상: 프로모션이 연결되면 그 프로모션 대상 상품(SKU)만, 아니면 기간 전체. 이벤트 채널이 있으면 그 채널만.
     * - 평시 대비 증감률(%) = 직전 같은 길이 기간 대비 (이벤트 매출 − 직전 매출) ÷ 직전 매출 × 100. 직전 매출이 0이면 비움.
     */
    @Transactional
    public EventSalesAggregateResponse aggregateEventSales(Long eventId) {
        DimEvent event = eventRepository.findById(eventId)
                .orElseThrow(() -> BusinessRuleException.notFound("이벤트를 찾을 수 없습니다."));
        int count = rebuildEventSales(event, LocalDate.now());
        return new EventSalesAggregateResponse(
                count, eventId, event.getStartDate() + " ~ " + event.getEndDate());
    }

    /** 진행 중이거나 어제 끝난 이벤트의 ID. 새벽 스케줄러가 이 이벤트들을 다시 집계한다. */
    public List<Long> runningEventIds(LocalDate today) {
        return eventRepository
                .findByStartDateLessThanEqualAndEndDateGreaterThanEqual(today, today.minusDays(1)).stream()
                .map(DimEvent::getEventId)
                .toList();
    }

    private int rebuildEventSales(DimEvent event, LocalDate today) {
        eventSalesRepository.deleteByEventId(event.getEventId());
        LocalDate from = event.getStartDate();
        if (from.isAfter(today)) return 0;
        LocalDate to = event.getEndDate().isBefore(today) ? event.getEndDate() : today;
        long days = ChronoUnit.DAYS.between(from, to) + 1;

        // 대상 상품(SKU) 조건: 연결 프로모션의 대상 상품, 대상 카테고리(대분류면 하위 중분류 포함)의 상품. 둘 다 있으면 모두 만족하는 상품만 본다.
        Set<String> targetProducts = null;
        if (event.getPromotionId() != null) {
            List<String> masterIds = promotionProductRepository
                    .findByPromotionIdOrderByCreatedAtDesc(event.getPromotionId()).stream()
                    .map(DimPromotionProduct::getMasterProductId)
                    .toList();
            targetProducts = masterIds.isEmpty()
                    ? new HashSet<>()
                    : new HashSet<>(productRepository.findProductIdsByMasterProductIds(masterIds));
        }
        if (event.getTargetCategoryId() != null) {
            Set<Long> categoryIds = new HashSet<>();
            categoryIds.add(event.getTargetCategoryId());
            categoryRepository.findByParentCategoryId(event.getTargetCategoryId())
                    .forEach(child -> categoryIds.add(child.getCategoryId()));
            Set<String> inCategory = new HashSet<>(productRepository.findProductIdsByCategoryIds(categoryIds));
            if (targetProducts == null) {
                targetProducts = inCategory;
            } else {
                targetProducts.retainAll(inCategory);
            }
        }
        String channelId = event.getChannelId() == null || event.getChannelId().isBlank() ? null : event.getChannelId();

        Map<List<String>, BigDecimal[]> current = collectSales(from, to, targetProducts, channelId);
        LocalDate previousTo = from.minusDays(1);
        Map<List<String>, BigDecimal[]> previous = collectSales(previousTo.minusDays(days - 1), previousTo, targetProducts, channelId);

        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        for (Map.Entry<List<String>, BigDecimal[]> entry : current.entrySet()) {
            BigDecimal amount = entry.getValue()[0];
            BigDecimal[] base = previous.get(entry.getKey());
            MartEventSales mes = new MartEventSales();
            mes.setEventId(event.getEventId());
            mes.setProductId(entry.getKey().get(0));
            mes.setChannelId(entry.getKey().get(1));
            mes.setSalesAmount(amount);
            mes.setSalesQty(entry.getValue()[1].intValue());
            if (base != null && base[0].signum() > 0) {
                mes.setVsNormalUplift(amount.subtract(base[0]).multiply(BigDecimal.valueOf(100))
                        .divide(base[0], 2, RoundingMode.HALF_UP));
            }
            mes.setCreatedAt(now);
            mes.setUpdatedAt(now);
            eventSalesRepository.save(mes);
            count++;
        }
        return count;
    }

    /** 기간의 상품·채널별 [매출액, 수량]. targetProducts·channelId가 null이면 그 조건은 걸지 않는다. */
    private Map<List<String>, BigDecimal[]> collectSales(LocalDate from, LocalDate to, Set<String> targetProducts, String channelId) {
        Map<List<String>, BigDecimal[]> result = new LinkedHashMap<>();
        for (Object[] row : salesRepository.aggregateByProductAndChannelBetween(from, to)) {
            String productId = (String) row[0];
            String rowChannel = (String) row[1];
            if (targetProducts != null && !targetProducts.contains(productId)) continue;
            if (channelId != null && !channelId.equals(rowChannel)) continue;
            result.put(List.of(productId, rowChannel), new BigDecimal[]{
                    (BigDecimal) row[2], BigDecimal.valueOf(((Number) row[3]).longValue())});
        }
        return result;
    }
}
