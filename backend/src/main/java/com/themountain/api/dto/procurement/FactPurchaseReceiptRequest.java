package com.themountain.api.dto.procurement;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactPurchaseReceipt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactPurchaseReceiptRequest {
    @NotBlank(message = "poId은(는) 필수입니다.")
    @Size(max = 255, message = "poId은(는) 255자 이하여야 합니다.")
    private String poId;

    @NotNull(message = "materialId은(는) 필수입니다.")
    private Long materialId;

    @NotNull(message = "receivedQty은(는) 필수입니다.")
    @DecimalMin(value = "0.000001", message = "receivedQty은(는) 0보다 커야 합니다.")
    private BigDecimal receivedQty;

    @NotNull(message = "receivedDate은(는) 필수입니다.")
    @DateRange private LocalDate receivedDate;

    @NotBlank(message = "warehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "warehouseId은(는) 255자 이하여야 합니다.")
    private String warehouseId;

    public FactPurchaseReceipt toEntity() {
        FactPurchaseReceipt entity = new FactPurchaseReceipt();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
