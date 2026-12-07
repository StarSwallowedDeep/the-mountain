package com.themountain.api.dto.inventory;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** 재고 실사 보정 등록 요청. 전산 재고와 차이는 서버가 계산한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStockAdjustmentRequest {
    @NotBlank(message = "상품을 선택해 주세요.")
    @Size(max = 255, message = "상품 ID는 255자 이하여야 합니다.")
    private String productId;

    @Size(max = 255, message = "창고 ID는 255자 이하여야 합니다.")
    private String warehouseId;

    private Long storeId;

    @NotNull(message = "실사 수량을 입력해 주세요.")
    @PositiveOrZero(message = "실사 수량은 0 이상이어야 합니다.")
    private Integer countedQty;

    @NotNull(message = "보정일을 선택해 주세요.")
    @DateRange private LocalDate adjustDate;

    @NotBlank(message = "보정 사유를 입력해 주세요.")
    @Size(max = 255, message = "보정 사유는 255자 이하여야 합니다.")
    private String reason;
}
