package com.themountain.api.dto.history;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.HistProductPrice;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** HistProductPrice 등록·수정 요청. 기존 JSON 필드명과 타입을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistProductPriceRequest {
    private String productId;
    private Long policyId;
    private BigDecimal price;
    @DateRange(maxFutureDays = 1825) private LocalDate effectiveFrom;
    @DateRange(maxFutureDays = 1825) private LocalDate effectiveTo;
    public HistProductPrice toEntity() {
        HistProductPrice entity = new HistProductPrice();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
