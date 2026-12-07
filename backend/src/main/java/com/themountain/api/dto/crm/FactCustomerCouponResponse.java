package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCustomerCoupon;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactCustomerCoupon 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCustomerCouponResponse {
    private Long customerCouponId;
    private String customerId;
    private Long couponId;
    private String couponName;
    private LocalDate issuedDate;
    private String used;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCustomerCouponResponse from(FactCustomerCoupon entity) {
        FactCustomerCouponResponse response = new FactCustomerCouponResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
