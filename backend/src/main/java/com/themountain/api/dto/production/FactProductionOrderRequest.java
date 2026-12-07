package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactProductionOrder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductionOrderRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    @Size(max = 255, message = "productId은(는) 255자 이하여야 합니다.")
    private String productId;

    @NotNull(message = "factoryId은(는) 필수입니다.")
    private Long factoryId;

    @NotNull(message = "orderQty은(는) 필수입니다.")
    @Positive(message = "orderQty은(는) 1 이상이어야 합니다.")
    private Integer orderQty;

    @NotNull(message = "orderDate은(는) 필수입니다.")
    @DateRange private LocalDate orderDate;

    @DateRange(maxFutureDays = 1825) private LocalDate dueDate;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @AssertTrue(message = "납기일은 주문일보다 빠를 수 없습니다.")
    public boolean isDueDateNotBeforeOrderDate() {
        return orderDate == null || dueDate == null || !dueDate.isBefore(orderDate);
    }

    public FactProductionOrder toEntity() {
        FactProductionOrder entity = new FactProductionOrder();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
