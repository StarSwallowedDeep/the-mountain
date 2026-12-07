package com.themountain.api.dto.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartAddRequest {

    private String customerId;
    private String guestId;

    @NotBlank(message = "상품 ID는 필수입니다.")
    private String productId;

    private String productName;
    private String productImage;

    @NotBlank(message = "색상은 필수입니다.")
    private String color;

    @NotBlank(message = "사이즈는 필수입니다.")
    private String size;

    @NotNull(message = "수량은 필수입니다.")
    @Min(value = 1, message = "수량은 1 이상이어야 합니다.")
    private Integer qty;
}
