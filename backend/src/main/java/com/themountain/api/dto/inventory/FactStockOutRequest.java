package com.themountain.api.dto.inventory;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** 매장 출고·폐기 출고 수동 등록 요청. 채널 출고·교환 출고는 배송·교환에서 자동으로 만들어진다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStockOutRequest {
    @NotBlank(message = "상품을 선택해 주세요.")
    @Size(max = 255, message = "상품 ID는 255자 이하여야 합니다.")
    private String productId;

    @Size(max = 255, message = "창고 ID는 255자 이하여야 합니다.")
    private String warehouseId;

    @NotNull(message = "수량을 입력해 주세요.")
    @Positive(message = "수량은 1 이상이어야 합니다.")
    private Integer qty;

    @NotBlank(message = "출고 유형을 선택해 주세요.")
    @Size(max = 20, message = "출고 유형은 20자 이하여야 합니다.")
    private String destType;

    @NotNull(message = "출고일을 입력해 주세요.")
    @DateRange private LocalDate stockOutDate;

    private Long storeId;

    @Size(max = 255, message = "사유는 255자 이하여야 합니다.")
    private String reason;
}
