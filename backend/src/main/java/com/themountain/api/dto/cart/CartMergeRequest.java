package com.themountain.api.dto.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartMergeRequest {

    @NotBlank(message = "customerId는 필수입니다.")
    private String customerId;

    @NotBlank(message = "guestId는 필수입니다.")
    private String guestId;
}
