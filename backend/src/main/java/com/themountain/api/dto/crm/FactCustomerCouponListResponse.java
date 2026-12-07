package com.themountain.api.dto.crm;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 고객명과 쿠폰명을 함께 제공하는 고객 쿠폰 목록 응답 DTO. */
public record FactCustomerCouponListResponse(
        Long customerCouponId,
        String customerId,
        String customerName,
        Long couponId,
        String couponName,
        LocalDate issuedDate,
        String used,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
