package com.themountain.api.dto.procurement;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.HistSupplierPrice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.dto.ValidationPatterns;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistSupplierPriceRequest {
    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;

    @NotNull(message = "materialId은(는) 필수입니다.")
    private Long materialId;

    @NotNull(message = "effectiveDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate effectiveDate;

    @NotNull(message = "unitPrice은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "unitPrice은(는) 0 이상이어야 합니다.")
    private BigDecimal unitPrice;

    @NotBlank(message = "unit은(는) 필수입니다.")
    @Size(max = 20, message = "unit은(는) 20자 이하여야 합니다.")
    @Pattern(regexp = ValidationPatterns.MATERIAL_UNIT, message = "단위는 m, 개, kg, yd, 롤, set 중에서 선택하세요.")
    private String unit;

    public HistSupplierPrice toEntity() {
        HistSupplierPrice entity = new HistSupplierPrice();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
