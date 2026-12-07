package com.themountain.api.controller;

import com.themountain.api.dto.promotion.CouponTargetCustomerResponse;
import com.themountain.api.dto.promotion.EventSalesAggregateResponse;
import com.themountain.api.dto.promotion.IssueCouponRequest;
import com.themountain.api.dto.promotion.IssueCouponResponse;
import com.themountain.api.service.AdminEventsService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 어드민 전용 이벤트·프로모션 관리 API
 * - 쿠폰 조건 발급 (전체/등급/세그먼트/특정 고객)
 * - 이벤트 매출 수동 집계
 */
@RestController
@RequestMapping("/api/admin/events")
@RequiredArgsConstructor
public class AdminEventsController {

    private final AdminEventsService service;

    /** 고객 검색 (쿠폰 발급 대상 선택) */
    @GetMapping("/customers/search")
    public List<CouponTargetCustomerResponse> searchCustomers(@RequestParam String keyword) {
        return service.searchCustomers(keyword);
    }

    /** 쿠폰 발급 */
    @PostMapping("/coupons/{couponId}/issue")
    public IssueCouponResponse issueCoupon(
            @PathVariable Long couponId,
            @Valid @RequestBody IssueCouponRequest body
    ) {
        return service.issueCoupon(couponId, body);
    }

    /** 이벤트 매출 집계 (수동 트리거) */
    @PostMapping("/events/{eventId}/aggregate")
    public EventSalesAggregateResponse aggregateEventSales(@PathVariable Long eventId) {
        return service.aggregateEventSales(eventId);
    }
}
