package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimCoupon;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DimCouponResponse {
    private Long couponId;
    private String couponName;
    private BigDecimal discountValue;
    private Integer issueCount;
    private Integer usedCount;
    private LocalDate validFrom;
    private LocalDate validTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCouponResponse from(DimCoupon entity) {
        DimCouponResponse response = new DimCouponResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
