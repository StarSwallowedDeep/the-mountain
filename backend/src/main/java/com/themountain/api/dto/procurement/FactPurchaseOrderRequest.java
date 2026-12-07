package com.themountain.api.dto.procurement;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactPurchaseOrder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactPurchaseOrderRequest {
    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;

    @NotNull(message = "orderDate은(는) 필수입니다.")
    @DateRange private LocalDate orderDate;

    @DateRange(maxFutureDays = 1825) private LocalDate expectedDate;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @AssertTrue(message = "납품 예정일은 발주일보다 빠를 수 없습니다.")
    public boolean isExpectedDateNotBeforeOrderDate() {
        return orderDate == null || expectedDate == null || !expectedDate.isBefore(orderDate);
    }

    public FactPurchaseOrder toEntity() {
        FactPurchaseOrder entity = new FactPurchaseOrder();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
