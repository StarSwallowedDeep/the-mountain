package com.themountain.api.dto.inventory;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactTransfer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactTransferRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    @Size(max = 255, message = "productId은(는) 255자 이하여야 합니다.")
    private String productId;

    @NotBlank(message = "fromWarehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "fromWarehouseId은(는) 255자 이하여야 합니다.")
    private String fromWarehouseId;

    @NotBlank(message = "toWarehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "toWarehouseId은(는) 255자 이하여야 합니다.")
    private String toWarehouseId;

    @NotNull(message = "qty은(는) 필수입니다.")
    @Positive(message = "qty은(는) 1 이상이어야 합니다.")
    private Integer qty;

    @NotNull(message = "transferDate은(는) 필수입니다.")
    @DateRange private LocalDate transferDate;

    public FactTransfer toEntity() {
        FactTransfer entity = new FactTransfer();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
