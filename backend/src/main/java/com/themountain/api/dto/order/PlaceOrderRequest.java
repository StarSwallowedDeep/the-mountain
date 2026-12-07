package com.themountain.api.dto.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlaceOrderRequest {

    @NotBlank(message = "수령인 이름은 필수입니다.")
    @Size(max = 50, message = "수령인 이름은 50자 이하여야 합니다.")
    private String shippingName;

    @NotBlank(message = "연락처는 필수입니다.")
    @Size(max = 20, message = "연락처는 20자 이하여야 합니다.")
    private String shippingPhone;

    @NotBlank(message = "배송지 주소는 필수입니다.")
    @Size(max = 200, message = "배송 주소는 200자 이하여야 합니다.")
    private String shippingAddress;

    @NotBlank(message = "결제 수단은 필수입니다.")
    @Size(max = 20, message = "결제 수단은 20자 이하여야 합니다.")
    private String paymentMethod;

    private BigDecimal couponAmount = BigDecimal.ZERO;
    private Long couponId;         // 선택한 쿠폰 ID
    private BigDecimal pointAmount = BigDecimal.ZERO;

    // 비회원 주문 시 사용
    @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
    private String guestEmail;
    @Size(max = 100, message = "비회원 식별자는 100자 이하여야 합니다.")
    private String guestId;  // 비회원 장바구니 식별자 (sessionStorage UUID)
}
