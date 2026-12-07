package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactPurchaseOrderItem;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactPurchaseOrderItemRequest {
    @NotBlank(message = "poId은(는) 필수입니다.")
    @Size(max = 255, message = "poId은(는) 255자 이하여야 합니다.")
    private String poId;

    @NotNull(message = "materialId은(는) 필수입니다.")
    private Long materialId;

    @NotNull(message = "qty은(는) 필수입니다.")
    @DecimalMin(value = "0.000001", message = "qty은(는) 0보다 커야 합니다.")
    private BigDecimal qty;

    @NotNull(message = "unitPrice은(는) 필수입니다.")
    @PositiveOrZero(message = "단가는 0 이상이어야 합니다.")
    private BigDecimal unitPrice;

    public FactPurchaseOrderItem toEntity() {
        FactPurchaseOrderItem entity = new FactPurchaseOrderItem();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
