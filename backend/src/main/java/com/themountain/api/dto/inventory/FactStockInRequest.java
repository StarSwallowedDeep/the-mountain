package com.themountain.api.dto.inventory;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactStockIn;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStockInRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    @Size(max = 255, message = "productId은(는) 255자 이하여야 합니다.")
    private String productId;

    @NotBlank(message = "warehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "warehouseId은(는) 255자 이하여야 합니다.")
    private String warehouseId;

    @NotNull(message = "qty은(는) 필수입니다.")
    @Positive(message = "qty은(는) 1 이상이어야 합니다.")
    private Integer qty;

    @NotBlank(message = "sourceType은(는) 필수입니다.")
    @Size(max = 255, message = "sourceType은(는) 255자 이하여야 합니다.")
    private String sourceType;

    @NotNull(message = "입고일은 필수입니다.")
    @DateRange private LocalDate stockInDate;

    @Size(max = 255, message = "prodOrderId은(는) 255자 이하여야 합니다.")
    private String prodOrderId;

    private Long returnId;

    public FactStockIn toEntity() {
        FactStockIn entity = new FactStockIn();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
