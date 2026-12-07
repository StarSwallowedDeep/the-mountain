package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactMaterialReturn;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactMaterialReturnRequest {
    @NotBlank(message = "lotId은(는) 필수입니다.")
    @Size(max = 255, message = "lotId은(는) 255자 이하여야 합니다.")
    private String lotId;

    @NotNull(message = "materialId은(는) 필수입니다.")
    private Long materialId;

    @NotBlank(message = "warehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "warehouseId은(는) 255자 이하여야 합니다.")
    private String warehouseId;

    @NotNull(message = "returnedQty은(는) 필수입니다.")
    @DecimalMin(value = "0.000001", message = "returnedQty은(는) 0보다 커야 합니다.")
    private BigDecimal returnedQty;

    @NotNull(message = "returnDate은(는) 필수입니다.")
    @DateRange private LocalDate returnDate;

    @Size(max = 255, message = "reason은(는) 255자 이하여야 합니다.")
    private String reason;

    public FactMaterialReturn toEntity() {
        FactMaterialReturn entity = new FactMaterialReturn();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
