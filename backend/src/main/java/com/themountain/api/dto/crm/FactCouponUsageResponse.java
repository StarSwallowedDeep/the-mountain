package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCouponUsage;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactCouponUsage 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCouponUsageResponse {
    private Long usageId;
    private Long couponId;
    private String couponName;
    private String customerId;
    private String orderId;
    private LocalDate usedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCouponUsageResponse from(FactCouponUsage entity) {
        FactCouponUsageResponse response = new FactCouponUsageResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
