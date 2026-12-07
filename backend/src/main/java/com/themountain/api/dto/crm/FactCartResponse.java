package com.themountain.api.dto.crm;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactCart;
import lombok.Data;
import java.time.LocalDateTime;

/** FactCart 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactCartResponse {
    private Long cartId;
    private String customerId;
    private String guestId;
    private String productId;
    private String productName;
    private String productImage;
    private String color;
    private String size;
    private Integer qty;
    private LocalDateTime addedAt;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCartResponse from(FactCart entity) {
        FactCartResponse response = new FactCartResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
