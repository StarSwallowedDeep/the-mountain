package com.themountain.api.dto.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 배송 시작 전 주문의 배송/연락 정보만 변경한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateOrderShippingRequest {
    @Size(max = 50, message = "수령인 이름은 50자 이하여야 합니다.")
    private String shippingName;

    @Size(max = 20, message = "연락처는 20자 이하여야 합니다.")
    private String shippingPhone;

    @Size(max = 200, message = "배송 주소는 200자 이하여야 합니다.")
    private String shippingAddress;

    @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
    private String guestEmail;
}
